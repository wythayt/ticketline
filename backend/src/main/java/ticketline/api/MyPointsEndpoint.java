package ticketline.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST endpoint for reward points placeholder responses.
 */
@RestController
@RequestMapping("/api/my-points")
public class MyPointsEndpoint {

    /**
     * Returns a static points response.
     *
     * @return map with points value
     */
    @GetMapping
    public Map<String, Integer> getPoints() {
        return Map.of("points", 0);
    }
}
