package ticketline.application.ticket;

import org.springframework.stereotype.Component;
import ticketline.infrastructure.config.properties.TicketScanProperties;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Builds public scan URLs for tickets.
 *
 * Combines base URL and scan path from configuration
 * and appends the encoded ticket number.
 */
@Component
public class TicketScanUrlBuilder {

    private final TicketScanProperties props;

    /**
     * Creates the URL builder with scan-related configuration.
     *
     * @param props scan URL configuration properties
     */
    public TicketScanUrlBuilder(TicketScanProperties props) {
        this.props = props;
    }

    /**
     * Builds a public scan URL for the given ticket number.
     *
     * @param ticketNumber ticket identifier
     * @return fully qualified scan URL
     */
    public String build(String ticketNumber) {
        String base = trimTrailingSlash(props.getPublicBaseUrl());
        String path = normalizePath(props.getPath());
        String encoded = URLEncoder.encode(ticketNumber, StandardCharsets.UTF_8);
        return base + path + "/" + encoded;
    }

    /**
     * Removes trailing slashes from a URL base.
     *
     * @param s input string
     * @return string without trailing slashes
     */
    private String trimTrailingSlash(String s) {
        if (s == null) return "";
        while (s.endsWith("/")) s = s.substring(0, s.length() - 1);
        return s;
    }

    /**
     * Normalizes a path to the form "/segment".
     *
     * @param s input path
     * @return normalized path starting with a single slash
     */
    private String normalizePath(String s) {
        if (s == null || s.isBlank()) return "/scan";
        s = s.trim();

        while (s.startsWith("/")) s = s.substring(1);
        while (s.endsWith("/")) s = s.substring(0, s.length() - 1);

        return "/" + s;
    }
}
