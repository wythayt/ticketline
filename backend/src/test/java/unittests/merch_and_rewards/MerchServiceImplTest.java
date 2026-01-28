package unittests.merch_and_rewards;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import ticketline.api.dto.MerchDto;
import ticketline.api.mapper.MerchMapper;
import ticketline.application.impl.MerchServiceImpl;
import ticketline.domain.model.CartItem;
import ticketline.domain.model.Merch;
import ticketline.domain.model.User;
import ticketline.domain.repository.CartItemRepository;
import ticketline.domain.repository.MerchRepository;
import ticketline.domain.repository.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class MerchServiceImplTest {

    @Mock
    MerchRepository merchRepository;
    @Mock
    MerchMapper merchMapper;
    @Mock
    UserRepository userRepository;
    @Mock
    CartItemRepository cartItemRepository;

    MerchServiceImpl service;

    @BeforeEach
    void setup() {
        service = new MerchServiceImpl(merchRepository, merchMapper, userRepository, cartItemRepository);
    }

    @Test
    void getAllMerch_mapsEntitiesToDtos() {
        Merch m1 = mock(Merch.class);
        Merch m2 = mock(Merch.class);
        when(merchRepository.findAll()).thenReturn(List.of(m1, m2));

        MerchDto d1 = mock(MerchDto.class);
        MerchDto d2 = mock(MerchDto.class);
        when(merchMapper.merchToDto(m1)).thenReturn(d1);
        when(merchMapper.merchToDto(m2)).thenReturn(d2);

        List<MerchDto> res = service.getAllMerch();

        assertThat(res).containsExactly(d1, d2);
        verify(merchRepository).findAll();
    }

    @Test
    void addPointsToUser_adds10PercentRounded() {
        User user = mock(User.class);
        when(user.getRewordPoints()).thenReturn(100);

        // total * 0.1 = 9.9 => round => 10
        service.addPointsToUser(user, 99.0);

        verify(user).setRewordPoints(110);
        verify(userRepository).save(user);
    }

    @Test
    void addPointsToUser_roundsHalfUp_likeMathRound() {
        User user = mock(User.class);
        when(user.getRewordPoints()).thenReturn(0);

        // 5.0 * 0.1 = 0.5 => round => 1
        service.addPointsToUser(user, 5.0);

        verify(user).setRewordPoints(1);
        verify(userRepository).save(user);
    }

    @Test
    void takePointsFromUser_subtractsAndSaves() {
        User user = mock(User.class);
        when(user.getRewordPoints()).thenReturn(50);

        service.takePointsFromUser(user, 12);

        verify(user).setRewordPoints(38);
        verify(userRepository).save(user);
    }

    @Test
    void getUserPoints_returnsUsersPoints() {
        User user = mock(User.class);
        when(user.getRewordPoints()).thenReturn(77);

        int res = service.getUserPoints(user);

        assertThat(res).isEqualTo(77);
    }

    @Test
    void changedMerchQuantity_updatesAndSaves() {
        Merch merch = mock(Merch.class);

        service.changedMerchQuantity(merch, 9);

        verify(merch).setQuantity(9);
        verify(merchRepository).save(merch);
    }

    @Test
    void getMerchCartItem_delegatesToRepository() {
        CartItem item = mock(CartItem.class);
        when(cartItemRepository.findMerchItemByUserIdAndMerchId(1L, 2L)).thenReturn(Optional.of(item));

        Optional<CartItem> res = service.getMerchCartItem(1L, 2L);

        assertThat(res).contains(item);
        verify(cartItemRepository).findMerchItemByUserIdAndMerchId(1L, 2L);
    }
}

