package ticketline.application.admin;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ticketline.api.dto.admin.UserSearchResultDto;
import ticketline.application.auth.password_reset.PasswordResetService;
import ticketline.application.email.EmailService;
import ticketline.application.auth.password_reset.ResetInitiator;
import ticketline.domain.model.User;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.exception.NotFoundException;

import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class AdminUserServiceImpl implements AdminUserService {
    private static final Duration CACHE_TTL = Duration.ofSeconds(30);
    private static final int CACHE_MAX_SIZE = 128;
    private final Map<CacheKey, CachedResult> cache = new ConcurrentHashMap<>();
    private final UserRepository userRepository;
    private final PasswordResetService passwordResetService;
    private final EmailService emailService;
    private final Logger log = LoggerFactory.getLogger(AdminUserServiceImpl.class);

    public AdminUserServiceImpl(UserRepository userRepository, PasswordResetService passwordResetService, EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordResetService = passwordResetService;
        this.emailService = emailService;
    }

    @Override
    public List<UserSearchResultDto> search(String emailLike, String role, String status, boolean showAll) {
        String normalizedEmail = normalize(emailLike);
        String normalizedRole = normalize(role);
        String normalizedStatus = normalize(status);

        boolean hasFilters = !normalizedEmail.isEmpty() || !normalizedRole.isEmpty() || !normalizedStatus.isEmpty();
        if (!showAll && !hasFilters) {
            log.debug("Admin user search rejected due to empty filters");
            return List.of();
        }

        StatusFilter statusFilter = parseStatus(normalizedStatus);
        CacheKey key = new CacheKey(normalizedEmail, normalizedRole, normalizedStatus, showAll);
        CachedResult cached = cache.get(key);
        Instant now = Instant.now();
        if (cached != null && cached.expiresAt.isAfter(now)) {
            log.debug("Admin user search cache hit: emailLike={}, role={}, status={}", normalizedEmail, normalizedRole, normalizedStatus);
            return cached.results;
        }

        log.debug("Admin user search executing: emailLike={}, role={}, status={}, showAll={}",
            normalizedEmail, normalizedRole, normalizedStatus, showAll);
        List<User> candidates = userRepository.searchAdminUsers(normalizedEmail, normalizedRole);
        List<UserSearchResultDto> results = candidates.stream()
            .filter(user -> matchesEmail(user, normalizedEmail))
            .filter(user -> matchesRole(user, normalizedRole))
            .filter(user -> matchesStatus(user, statusFilter))
            .map(this::toDto)
            .collect(Collectors.toList());

        cacheIfPossible(key, results, now);
        return results;
    }

    @Override
    public void lockUser(Long id, String actorEmail) {
        User user = findUser(id);
        String actor = actorEmail == null ? "" : actorEmail;
        if (user.getEmail() != null && user.getEmail().equalsIgnoreCase(actor)) {
            throw new IllegalArgumentException("Cannot lock own account");
        }
        user.setLocked(true);
        user.setLockTimestamp(OffsetDateTime.now());
        userRepository.save(user);
        emailService.sendAdminLockNotificationMail(user);
        log.info("ADMIN lock user: actor={}, userId={}, email={}", actor, user.getId(), user.getEmail());
    }

    @Override
    public void unlockUser(Long id, String actorEmail) {
        User user = findUser(id);
        user.setLocked(false);
        user.setLockReason(null);
        user.setLockTimestamp(null);
        userRepository.save(user);
        log.info("ADMIN unlock user: actor={}, userId={}, email={}", actorEmail, user.getId(), user.getEmail());
    }

    @Override
    public void requestPasswordReset(Long id, String actorEmail) {
        User user = findUser(id);
        passwordResetService.requestReset(user.getEmail(), ResetInitiator.ADMIN);
        log.info("ADMIN password reset requested: actor={}, userId={}, email={}", actorEmail, user.getId(), user.getEmail());
    }

    private User findUser(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("User id is required");
        }
        User user = userRepository.findById(id.longValue());
        if (user == null) {
            throw new NotFoundException("User not found with id: " + id);
        }
        return user;
    }

    private boolean matchesEmail(User user, String emailLike) {
        if (emailLike.isEmpty()) {
            return true;
        }
        String email = user.getEmail() == null ? "" : user.getEmail().toLowerCase(Locale.ROOT);
        return email.contains(emailLike.toLowerCase(Locale.ROOT));
    }

    private boolean matchesRole(User user, String role) {
        if (role.isEmpty()) {
            return true;
        }
        String userRole = user.getRole() == null ? "" : user.getRole();
        return userRole.equalsIgnoreCase(role);
    }

    private boolean matchesStatus(User user, StatusFilter statusFilter) {
        if (statusFilter == null) {
            return true;
        }
        return switch (statusFilter) {
            case ACTIVE -> isActiveUser(user);
            case INACTIVE -> !isActiveUser(user);
            case LOCKED -> user.isLocked();
        };
    }

    private StatusFilter parseStatus(String status) {
        if (status.isEmpty()) {
            return null;
        }
        return switch (status.toUpperCase(Locale.ROOT)) {
            case "ACTIVE" -> StatusFilter.ACTIVE;
            case "INACTIVE" -> StatusFilter.INACTIVE;
            case "LOCKED" -> StatusFilter.LOCKED;
            default -> throw new IllegalArgumentException("Unsupported status filter: " + status);
        };
    }

    private UserSearchResultDto toDto(User user) {
        UserSearchResultDto dto = new UserSearchResultDto();
        dto.setId(user.getId());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());
        dto.setLocked(user.isLocked());
        dto.setActive(isActiveUser(user));
        dto.setLastLoginAt(user.getLastLoginAt());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setLockTimestamp(user.getLockTimestamp());
        dto.setLockReason(user.getLockReason());
        return dto;
    }

    private boolean isActiveUser(User user) {
        if (user.isActivationPending()) {
            return false;
        }
        OffsetDateTime lastLoginAt = user.getLastLoginAt();
        if (lastLoginAt == null) {
            return false;
        }
        return lastLoginAt.isAfter(OffsetDateTime.now().minusYears(1));
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private void cacheIfPossible(CacheKey key, List<UserSearchResultDto> results, Instant now) {
        if (results.isEmpty()) {
            return;
        }
        if (cache.size() >= CACHE_MAX_SIZE) {
            cache.clear();
        }
        cache.put(key, new CachedResult(List.copyOf(new ArrayList<>(results)), now.plus(CACHE_TTL)));
    }

    private enum StatusFilter {
        ACTIVE,
        INACTIVE,
        LOCKED
    }

    private record CacheKey(String emailLike, String role, String status, boolean showAll) {
    }

    private record CachedResult(List<UserSearchResultDto> results, Instant expiresAt) {
    }
}
