package unittests.merch_and_rewards;

import org.junit.jupiter.api.Test;
import ticketline.api.MyPointsEndpoint;

import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class MyPointsEndpointTest {

    @Test
    void getPoints_returnsZero() {
        MyPointsEndpoint endpoint = new MyPointsEndpoint();

        Map<String, Integer> resp = endpoint.getPoints();

        assertThat(resp).containsEntry("points", 0);
    }
}
