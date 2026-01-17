package ticketline.application;

import ticketline.api.dto.MerchDto;
import ticketline.domain.model.User;

import java.util.List;

public interface MerchService {

    List<MerchDto> getAllMerch();

    void addPointsToUser(User user, int points);

    void takePointsFromUser(User user, int points);

    int getUserPoints(User user);
}
