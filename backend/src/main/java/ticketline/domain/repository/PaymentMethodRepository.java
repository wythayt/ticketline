package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ticketline.domain.model.PaymentMethod;
import ticketline.domain.model.User;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing PaymentMethod entities.
 */
@Repository
public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Long> {

    /**
     * Finds all payment methods associated with a specific user ID.
     *
     * @param userId the ID of the user
     * @return a list of PaymentMethod entities
     */
    List<PaymentMethod> findAllByUserId(Long userId);

    /**
     * Finds a payment method by user ID and payment reference.
     *
     * @param userId     the ID of the user
     * @param paymentRef the payment reference
     * @return an Optional containing the PaymentMethod if found, or empty if not found
     */
    Optional<PaymentMethod> findByUserIdAndPaymentRef(Long userId, String paymentRef);

    /**
     * Deletes all payment methods associated with a specific user.
     *
     * @param user the User entity whose payment methods are to be deleted
     */
    void deleteByUser(User user);
}
