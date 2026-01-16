package ticketline.application.impl;

import org.springframework.stereotype.Component;
import ticketline.api.dto.MerchDto;
import ticketline.api.mapper.MerchMapper;
import ticketline.application.MerchService;
import ticketline.domain.model.User;
import ticketline.domain.repository.MerchRepository;
import ticketline.domain.repository.UserRepository;

import java.util.List;

@Component
public class MerchServiceImpl implements MerchService {
    private final MerchRepository merchRepository;
    private final MerchMapper merchMapper;
    private final UserRepository userRepository;

    public MerchServiceImpl(MerchRepository merchRepository, MerchMapper merchMapper, UserRepository userRepository) {
        this.merchRepository = merchRepository;
        this.merchMapper = merchMapper;
        this.userRepository = userRepository;
    }

    @Override
    public List<MerchDto> getAllMerch() {
        return merchRepository.findAll().stream()
            .map(merchMapper::merchToDto)
            .toList();
    }

    @Override
    public void addPointsToUser(User user, int points) {
        int currentPoints = user.getRewordPoints();
        user.setRewordPoints(currentPoints + points);
        userRepository.save(user);
    }

    @Override
    public void takePointsFromUser(User user, int points) {
        int currentPoints = user.getRewordPoints();
        user.setRewordPoints(currentPoints - points);
        userRepository.save(user);
    }

    @Override
    public int getUserPoints(User user) {
        return user.getRewordPoints();
    }
}
