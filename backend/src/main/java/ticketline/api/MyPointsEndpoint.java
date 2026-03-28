package ticketline.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/my-points")
public class MyPointsEndpoint {

    @GetMapping
    public Map<String, Integer> getPoints() {
        return Map.of("points", 0);
    }
}
