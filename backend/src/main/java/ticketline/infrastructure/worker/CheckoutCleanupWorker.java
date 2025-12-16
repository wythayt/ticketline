package ticketline.infrastructure.worker;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ticketline.application.CheckoutService;

@Component
public class CheckoutCleanupWorker {

    private final CheckoutService checkoutService;

    public CheckoutCleanupWorker(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @Scheduled(fixedRate = 60000)
    public void run() {
        checkoutService.expireExpiredCheckouts();
    }
}
