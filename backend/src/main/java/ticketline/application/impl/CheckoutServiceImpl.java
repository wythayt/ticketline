package ticketline.application.impl;

import org.springframework.stereotype.Service;
import ticketline.api.dto.CheckoutDto;
import ticketline.application.CheckoutService;

@Service
public class CheckoutServiceImpl implements CheckoutService {
    @Override
    public long startCheckout(Long userId) {


        return 0;
    }

    @Override
    public CheckoutDto getStatus(long checkoutId, Long userId) {
        return null;
    }

    @Override
    public void pay(long checkoutId, Long userId) {

    }

    @Override
    public void cancel(long checkoutId, Long userId) {

    }

    @Override
    public void expireExpiredCheckouts() {

    }
}
