package ticketline.infrastructure.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties for public ticket scan URLs.
 *
 * Defines the base URL and path used to build
 * externally accessible ticket scan links.
 */
@Component
@ConfigurationProperties(prefix = "ticketline.scan")
public class TicketScanProperties {

    private String publicBaseUrl;
    private String path;

    /**
     * Returns the public base URL of the application.
     *
     * @return public base URL
     */
    public String getPublicBaseUrl() {
        return publicBaseUrl;
    }

    /**
     * Sets the public base URL of the application.
     *
     * @param publicBaseUrl public base URL
     */
    public void setPublicBaseUrl(String publicBaseUrl) {
        this.publicBaseUrl = publicBaseUrl;
    }

    /**
     * Returns the scan endpoint path.
     *
     * @return scan path
     */
    public String getPath() {
        return path;
    }

    /**
     * Sets the scan endpoint path.
     *
     * @param path scan path
     */
    public void setPath(String path) {
        this.path = path;
    }
}
