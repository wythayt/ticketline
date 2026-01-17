package ticketline.application.impl;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ticketline.api.dto.MerchDto;
import ticketline.api.mapper.MerchMapper;
import ticketline.application.MerchService;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.Merch;
import ticketline.domain.model.User;
import ticketline.domain.repository.CartItemRepository;
import ticketline.domain.repository.MerchRepository;
import ticketline.domain.repository.UserRepository;

import java.util.List;
import java.util.Optional;

@Component
public class MerchServiceImpl implements MerchService {
    private final MerchRepository merchRepository;
    private final MerchMapper merchMapper;
    private final UserRepository userRepository;
    private final CartItemRepository cartItemRepository;

    public MerchServiceImpl(MerchRepository merchRepository, MerchMapper merchMapper, UserRepository userRepository, CartItemRepository cartItemRepository) {
        this.merchRepository = merchRepository;
        this.merchMapper = merchMapper;
        this.userRepository = userRepository;
        this.cartItemRepository = cartItemRepository;
    }

    @Override
    public List<MerchDto> getAllMerch() {
        return merchRepository.findAll().stream()
            .map(merchMapper::merchToDto)
            .toList();
    }

    @Override
    public void addPointsToUser(User user, double total) {
        int currentPoints = user.getRewordPoints();

        user.setRewordPoints(currentPoints + Math.toIntExact(Math.round(total * 0.1)));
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

    @Override
    public void changedMerchQuantity(Merch merch, int quantity) {
        merch.setQuantity(quantity);
        merchRepository.save(merch);
    }

    @Override
    public Optional<CartItem> getMerchCartItem(Long userId, long merchId) {
        return cartItemRepository.findMerchItemByUserIdAndMerchId(userId, merchId);
    }
}
