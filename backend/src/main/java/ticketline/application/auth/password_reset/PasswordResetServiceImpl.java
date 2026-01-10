package ticketline.application.auth.password_reset;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ticketline.application.email.EmailService;
import ticketline.domain.model.PasswordResetToken;
import ticketline.domain.model.User;
import ticketline.domain.repository.PasswordResetTokenRepository;
import ticketline.domain.repository.UserRepository;
import ticketline.infrastructure.security.registration.PasswordHasher;
import ticketline.infrastructure.security.registration.SecureTokenGenerator;

@Service
@Transactional
public class PasswordResetServiceImpl implements PasswordResetService {
    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final SecureTokenGenerator tokenGenerator;
    private final PasswordHasher passwordHasher;
    private final EmailService mailSender;

    public PasswordResetServiceImpl(UserRepository userRepository,
                                    PasswordResetTokenRepository tokenRepository,
                                    SecureTokenGenerator tokenGenerator,
                                    PasswordHasher passwordHasher,
                                    EmailService mailSender) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.tokenGenerator = tokenGenerator;
        this.passwordHasher = passwordHasher;
        this.mailSender = mailSender;
    }

    @Override
    public void requestReset(String email, ResetInitiator initiator) {
       // TODO
    }

    @Override
    public void resetPassword(String token, String newPassword) {
        // TODO
    }

    protected PasswordResetToken createTokenForUser(User user) {
        // TODO
        return null;
    }
}
