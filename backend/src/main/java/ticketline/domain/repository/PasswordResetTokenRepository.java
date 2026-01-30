package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ticketline.domain.model.PasswordResetToken;
import ticketline.domain.model.User;

import java.util.Optional;

/**
 * Repository for persisting password reset tokens.
 */
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    /**
     * Finds a password reset token by its token string.
     *
     * @param token the token string
     * @return an Optional containing the PasswordResetToken if found
     */
    Optional<PasswordResetToken> findByToken(String token);

    /**
     * Deletes all password reset tokens associated with a specific user.
     *
     * @param user the User entity whose tokens are to be deleted
     */
    void deleteByUser(User user);
}