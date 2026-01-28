package ticketline.infrastructure.exception.unchecked;

public class DuplicatePaymentMethodException extends RuntimeException {

    private final String paymentRef;

    public DuplicatePaymentMethodException(String paymentRef) {
        super("Payment method already exists: " + paymentRef);
        this.paymentRef = paymentRef;
    }

    public String getPaymentRef() {
        return paymentRef;
    }
}
