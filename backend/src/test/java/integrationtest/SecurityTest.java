package ticketline.integrationtest;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(classes = ticketline.backend.BackendApplication.class)
@ActiveProfiles({"compose"})
public class SecurityTest {

    @Test
    void contextLoads_forSecurity() {
        // Replace with actual security integration tests
    }
}
