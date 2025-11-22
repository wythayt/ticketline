package ticketline.integrationtest;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

// Runs the full Spring context; profile 'compose' connects to local Postgres
@SpringBootTest(classes = ticketline.backend.BackendApplication.class)
@ActiveProfiles({"compose"})
public class MessageEndpointTest {

    @Test
    void contextLoads_forMessageEndpoint() {
        // Replace with MockMvc/RestAssured calls later
    }
}
