package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ticketline.domain.model.PaymentMethod;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Long> {

    List<PaymentMethod> findAllByUserId(Long userId);

    Optional<PaymentMethod> findByUserIdAndPaymentRef(Long userId, String paymentRef);

    // save and delete are inherited from JpaRepository
}
