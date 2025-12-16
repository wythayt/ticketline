package ticketline.application.user_account;

import ticketline.api.dto.user_account.CreatePaymentMethodRequestDto;
import ticketline.api.dto.user_account.PaymentMethodDto;
import ticketline.domain.model.PaymentMethod;

import java.util.List;

/**
 * Service interface for managing payment methods associated with user accounts.
 */
public interface PaymentMethodService {

    /**
     * Lists all payment methods for a given user.
     *
     * @param userId the ID of the user
     * @return a list of PaymentMethodDto representing the user's payment methods
     */
    List<PaymentMethodDto> list(Long userId);

    /**
     * Adds a new payment method for the current user.
     *
     * @param req the request DTO containing payment method details
     * @return the added PaymentMethodDto
     */
    PaymentMethodDto add(CreatePaymentMethodRequestDto req);

    /**
     * Deletes a payment method identified by its payment reference.
     *
     * @param paymentRef the reference of the payment method to delete
     */
    void delete(String paymentRef);
}
