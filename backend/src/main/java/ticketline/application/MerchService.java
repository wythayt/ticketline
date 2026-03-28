package ticketline.application;

import ticketline.api.dto.MerchDto;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.Merch;
import ticketline.domain.model.User;

import java.util.List;
import java.util.Optional;

public interface MerchService {

    List<MerchDto> getAllMerch();

    void addPointsToUser(User user, double total);

    void takePointsFromUser(User user, int points);

    int getUserPoints(User user);

    void changedMerchQuantity(Merch merch, int quantity);

    Optional<CartItem> getMerchCartItem(Long userId, long merchId);
}
