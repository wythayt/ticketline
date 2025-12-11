package ticketline.infrastructure.psp;

import org.springframework.stereotype.Component;

@Component
public class PSPClient {

    public String tokenizeCard(String pan, int expMonth, int expYear, String cvc) {
        return null;
    }

    public void deleteToken(String token) {
    }
}