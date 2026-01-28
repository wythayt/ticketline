package unittests.merch_and_rewards;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.security.core.Authentication;
import ticketline.api.MerchEndpoint;
import ticketline.api.dto.MerchDto;
import ticketline.application.MerchService;
import ticketline.domain.model.User;
import ticketline.domain.repository.UserRepository;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class MerchEndpointTest {

    @Mock MerchService merchService;
    @Mock UserRepository userRepository;
    @Mock Authentication authentication;

    MerchEndpoint endpoint;

    @BeforeEach
    void setup() {
        endpoint = new MerchEndpoint(merchService, userRepository);
    }

    @Test
    void getAllMerch_delegatesToService() {
        List<MerchDto> expected = List.of(mock(MerchDto.class), mock(MerchDto.class));
        when(merchService.getAllMerch()).thenReturn(expected);

        List<MerchDto> actual = endpoint.getAllMerch();

        assertThat(actual).isSameAs(expected);
        verify(merchService).getAllMerch();
    }

    @Test
    void getUserRewardPoints_returnsPoints_whenUserResolved() {
        when(authentication.getName()).thenReturn("a@b.com");
        User user = mock(User.class);
        when(userRepository.findByEmail("a@b.com")).thenReturn(user);

        when(merchService.getUserPoints(user)).thenReturn(88);

        Map<String, Integer> resp = endpoint.getUserRewardPoints(authentication);

        assertThat(resp).containsEntry("points", 88);
        verify(merchService).getUserPoints(user);
    }

    @Test
    void getUserRewardPoints_handlesNullAuthentication_ifServiceAllowsNull() {
        when(merchService.getUserPoints(null)).thenReturn(0);

        Map<String, Integer> resp = endpoint.getUserRewardPoints(null);

        assertThat(resp).containsEntry("points", 0);
        verifyNoInteractions(userRepository);
    }
}

