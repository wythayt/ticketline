package ticketline.application.admin;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ticketline.api.dto.admin.UserSearchResultDto;
import ticketline.application.auth.password_reset.PasswordResetService;
import ticketline.domain.repository.UserRepository;

import java.util.List;

@Service
public class AdminUserServiceImpl implements AdminUserService {
    private final UserRepository userRepository;
    private final PasswordResetService passwordResetService;
    private final Logger log = LoggerFactory.getLogger(AdminUserServiceImpl.class);

    public AdminUserServiceImpl(UserRepository userRepository, PasswordResetService passwordResetService) {
        this.userRepository = userRepository;
        this.passwordResetService = passwordResetService;
    }

    @Override
    public List<UserSearchResultDto> search(String emailLike, String role, String status, boolean showAll) {
        // TODO: implement admin user search with filters, pagination, and caching.
        log.info("TODO: implement admin user search");
        return List.of();
    }

    @Override
    public void lockUser(Long id, String actorEmail) {
        // TODO: enforce admin lock rules and audit logging.
        throw new UnsupportedOperationException("TODO: implement lock user");
    }

    @Override
    public void unlockUser(Long id, String actorEmail) {
        // TODO: remove lock and record audit details.
        throw new UnsupportedOperationException("TODO: implement unlock user");
    }

    @Override
    public void requestPasswordReset(Long id, String actorEmail) {
        // TODO: delegate to password reset service and record audit details.
        throw new UnsupportedOperationException("TODO: implement admin password reset");
    }
}
