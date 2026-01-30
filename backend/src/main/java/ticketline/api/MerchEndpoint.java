package ticketline.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ticketline.api.dto.MerchDto;
import ticketline.application.MerchService;
import ticketline.domain.model.User;
import ticketline.domain.repository.UserRepository;

import java.util.List;
import java.util.Map;

/**
 * REST endpoint for merch browsing and reward point lookup.
 */
@RestController
@RequestMapping("/api/merch")
public class MerchEndpoint {
    private final MerchService merchService;
    private final UserRepository userRepository;
    private static final Logger LOG = LoggerFactory.getLogger(CartEndpoint.class);


    public MerchEndpoint(MerchService merchService, UserRepository userRepository) {
        this.merchService = merchService;
        this.userRepository = userRepository;
    }

    /**
     * Returns all available merch items.
     *
     * @return list of merch items
     */
    @GetMapping
    public List<MerchDto> getAllMerch() {
        return merchService.getAllMerch();
    }

    /**
     * Returns the reward points for the authenticated user.
     *
     * @param authentication current authentication
     * @return map containing the points value
     */
    @GetMapping("/points")
    public Map<String, Integer> getUserRewardPoints(Authentication authentication) {
        int points = merchService.getUserPoints(resolveUser(authentication));
        return Map.of("points", points);
    }

    /**
     * Resolves the user from the given Authentication.
     * Takes the authenticated user's email from Spring Security
     * and finds the corresponding user in the database.
     * Returns null if the user is not authenticated
     * or if the user does not exist.
     *
     * @param authentication the current authentication
     * @return the user or null
     */
    private User resolveUser(Authentication authentication) {
        String authName = (authentication == null) ? null : authentication.getName();
        LOG.info("Resolving user - authenticatedUser={}", authName == null ? "null" : authName);
        if (authName == null) {
            LOG.warn("No authenticated user available on request to /api/cart");
            return null;
        }

        User user = userRepository.findByEmail(authName);
        if (user != null) {
            LOG.debug("Resolved user id={} for email={}", user.getId(), authName);
            return user;
        } else {
            LOG.warn("User not found for email={}", authName);
            return null;
        }
    }

}
