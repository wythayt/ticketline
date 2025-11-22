package ticketline.integrationtest;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(classes = ticketline.backend.BackendApplication.class)
@ActiveProfiles({"compose"})
public class HealthTest {

    @Test
    void contextLoads_health() {
        // Could hit /actuator/health with TestRestTemplate in future
    }
}
