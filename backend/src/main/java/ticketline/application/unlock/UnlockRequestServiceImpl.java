package ticketline.application.unlock;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import ticketline.api.dto.unlock.UnlockRequestCreateDto;
import ticketline.api.dto.unlock.UnlockRequestDto;
import ticketline.api.dto.unlock.UnlockResponseDto;
import ticketline.application.auth.login.UserLoginServiceImpl;
import ticketline.application.auth.password_reset.PasswordResetService;
import ticketline.application.auth.password_reset.ResetInitiator;
import ticketline.application.auth.validation.AuthFieldValidatorImpl;
import ticketline.application.email.EmailService;
import ticketline.domain.model.UnlockRequest;
import ticketline.domain.model.User;
import ticketline.api.dto.unlock.UnlockRequestStatus;
import ticketline.domain.repository.PasswordResetTokenRepository;
import ticketline.domain.repository.UnlockRequestRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.exception.NotFoundException;


import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UnlockRequestServiceImpl implements UnlockRequestService {

    private static final Logger LOG = LoggerFactory.getLogger(UnlockRequestServiceImpl.class);
    private final UnlockRequestRepository unlockRequestRepository;
    private final UserRepository userRepository;
    private final AuthFieldValidatorImpl validator;
    private final EmailService emailService;
    private final PasswordResetService passwordResetService;

    public UnlockRequestServiceImpl(UserRepository userRepository,
                                    UnlockRequestRepository unlockRequestRepository,
                                    AuthFieldValidatorImpl validator,
                                    EmailService emailService,
                                    PasswordResetService passwordResetService) {
        this.userRepository = userRepository;
        this.unlockRequestRepository = unlockRequestRepository;
        this.validator = validator;
        this.emailService = emailService;
        this.passwordResetService = passwordResetService;
    }
    @Override
    public UnlockResponseDto create(UnlockRequestCreateDto dto) {

        validator.validateEmail(dto.getEmail());
        String email = dto.getEmail();

        User user = userRepository.findByEmail(email);

        UnlockResponseDto response = new UnlockResponseDto();
        response.setMessage(
            "If the email exists, an unlock request has been created."
        );

        if (user == null) {
            LOG.warn("Unlock request attempt for non-existing email: {}", email);
            response.setId(null);
            return response;
        }

        if (!user.isLocked()) {
            LOG.info("Unlock request ignored because user is not locked. userId={}, email={}", user.getId(), email);
            response.setId(null);
            emailService.sendUnlockNotLockedMail(user);
            return response;
        }

        UnlockRequest request;

        boolean alreadyOpen =
            unlockRequestRepository.existsByUserIdAndStatus(
                user.getId(), UnlockRequestStatus.OPEN
            );

        if (alreadyOpen) {
            request = unlockRequestRepository
                .findFirstByUserIdAndStatusOrderByCreatedAtDesc(
                    user.getId(), UnlockRequestStatus.OPEN
                );
            emailService.sendUnlockAlreadyOpenRequestMail(user);
        } else {
            request = new UnlockRequest();
            request.setUserId(user.getId());
            request.setEmail(email);
            request.setStatus(UnlockRequestStatus.OPEN);
            request.setCreatedAt(OffsetDateTime.now());

            request = unlockRequestRepository.save(request);
            emailService.sendUnlockConfirmationMail(user);
        }

        response.setId(request.getId());
        return response;
    }

    @Override
    public List<UnlockRequestDto> list() {
        List<UnlockRequest> requests = unlockRequestRepository.findAllByOrderByCreatedAtDesc();

        List<Long> userIds = requests.stream()
            .map(UnlockRequest::getUserId)
            .distinct()
            .toList();

        Map<Long, User> usersById = userRepository.findAllById(userIds).stream()
            .collect(Collectors.toMap(User::getId, u -> u));

        return requests.stream()
            .map(r -> toDto(r, usersById.get(r.getUserId())))
            .toList();
    }

    @Override
    public Page<UnlockRequestDto> list(
        int page,
        int size,
        UnlockRequestStatus status,
        String resolvedBy,
        Sort.Direction sortDirection
    ) {
        int safePage = Math.max(0, page);
        int safeSize = size <= 0 ? 10 : size;
        Sort sort = Sort.by(sortDirection == null ? Sort.Direction.DESC : sortDirection, "createdAt");
        Pageable pageable = PageRequest.of(safePage, safeSize, sort);

        Page<UnlockRequest> requestsPage;
        if (resolvedBy != null && !resolvedBy.isBlank()) {
            UnlockRequestStatus effectiveStatus = status == null ? UnlockRequestStatus.RESOLVED : status;
            requestsPage = unlockRequestRepository.findAllByStatusAndResolvedByActiveUsers(
                effectiveStatus,
                resolvedBy,
                pageable
            );
        } else if (status != null) {
            requestsPage = unlockRequestRepository.findAllByStatusActiveUsers(status, pageable);
        } else {
            requestsPage = unlockRequestRepository.findAllActiveUsers(pageable);
        }

        List<UnlockRequest> requests = requestsPage.getContent();

        List<Long> userIds = requests.stream()
            .map(UnlockRequest::getUserId)
            .distinct()
            .toList();

        Map<Long, User> usersById = userRepository.findAllById(userIds).stream()
            .collect(Collectors.toMap(User::getId, u -> u));

        List<UnlockRequestDto> dtos = requests.stream()
            .map(r -> toDto(r, usersById.get(r.getUserId())))
            .toList();

        return new PageImpl<>(dtos, pageable, requestsPage.getTotalElements());
    }

    private UnlockRequestDto toDto(UnlockRequest r, User u) {
        UnlockRequestDto dto = new UnlockRequestDto();

        dto.setId(r.getId());
        dto.setUserId(r.getUserId());
        dto.setEmail(r.getEmail());
        dto.setStatus(r.getStatus());
        dto.setCreatedAt(r.getCreatedAt());
        dto.setResolvedAt(r.getResolvedAt());
        dto.setResolvedBy(r.getResolvedBy());

        if (u != null) {
            dto.setUserLockReason(u.getLockReason());
            dto.setUserLockTimestamp(u.getLockTimestamp());
            dto.setUserLastLoginAt(u.getLastLoginAt());
            dto.setUserCreatedAt(u.getCreatedAt());
            dto.setUserUpdatedAt(u.getUpdatedAt());
        }

        return dto;
    }

    @Override
    public void resolve(Long id, String adminEmail) {
        UnlockRequest request = unlockRequestRepository.findById(id)
            .orElseThrow(() ->
                new NotFoundException("Unlock request not found: " + id)
            );

        if (request.getStatus() == UnlockRequestStatus.RESOLVED) {
            LOG.info("Unlock request already resolved: {}", id);
            return;
        }

        User user = userRepository.findById(request.getUserId())
            .orElseThrow(() -> new NotFoundException("User not found"));

        user.setLocked(false);
        user.setFailedAttempts(0);
        user.setLockReason(null);
        user.setLockTimestamp(null);

        user.setTokenVersion(user.getTokenVersion() + 1);

        userRepository.save(user);

        request.setStatus(UnlockRequestStatus.RESOLVED);
        request.setResolvedAt(OffsetDateTime.now());
        request.setResolvedBy(adminEmail);

        unlockRequestRepository.save(request);

        passwordResetService.requestReset(user.getEmail(), ResetInitiator.ADMIN);

    }

    @Override
    public UnlockRequestDto getById(Long id) {
        UnlockRequest request = unlockRequestRepository.findById(id)
            .orElseThrow(() ->
                new NotFoundException("Unlock request not found: " + id)
            );

        User user = userRepository.findById(request.getUserId())
            .orElseThrow(() ->
                new NotFoundException("User not found for unlock request: " + id)
            );

        return toDto(request, user);
    }
}
