package ticketline.application.ticket;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ticketline.api.dto.TicketScanViewDto;
import ticketline.domain.model.Performance;
import ticketline.domain.model.Ticket;
import ticketline.domain.repository.PerformanceRepository;
import ticketline.domain.repository.TicketRepository;
import ticketline.infrastructure.Types.VenueType;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Application service for preparing data for the ticket scan UI.
 *
 * Resolves ticket and performance information and formats
 * it for presentation to the checker.
 */
@Service
public class TicketScanService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final TicketRepository ticketRepository;
    private final PerformanceRepository performanceRepository;

    /**
     * Creates the scan service with required repositories.
     *
     * @param ticketRepository repository for tickets
     * @param performanceRepository repository for performances
     */
    public TicketScanService(TicketRepository ticketRepository,
                             PerformanceRepository performanceRepository) {
        this.ticketRepository = ticketRepository;
        this.performanceRepository = performanceRepository;
    }

    /**
     * Builds a scan view DTO for the given ticket number.
     *
     * @param ticketNumberRaw raw ticket number from URL or QR code
     * @return view DTO for the scan/check UI
     * @throws IllegalArgumentException if ticket or performance is not found
     * @throws IllegalStateException if the ticket is cancelled
     */
    @Transactional(readOnly = true)
    public TicketScanViewDto getScanView(String ticketNumberRaw) {
        String ticketNumber = normalizeTicketNumber(ticketNumberRaw);

        Ticket t = ticketRepository.findByTicketNumber(ticketNumber)
            .orElseThrow(() -> new IllegalArgumentException("Ticket not found: " + ticketNumber));

        if (t.isCancelled()) {
            throw new IllegalStateException("Ticket is cancelled: " + ticketNumber);
        }

        Performance p = performanceRepository.findById(t.getPerformanceId())
            .orElseThrow(() -> new IllegalArgumentException(
                "Performance not found: " + t.getPerformanceId()
            ));

        VenueType type = t.getVenueType();

        TicketScanViewDto dto = new TicketScanViewDto();
        dto.ticketNumber = t.getTicketNumber();
        dto.eventTitle = p.getEvent().getTitle();

        LocalDateTime dt = LocalDateTime.of(p.getDate(), p.getTime());
        dto.date = dt.format(DATE_FMT);
        dto.time = dt.format(TIME_FMT);

        dto.venue = p.getVenue();
        dto.city = p.getCity();
        dto.venueType = type != null ? type.name() : null;
        dto.place = buildPlace(type, t);

        return dto;
    }

    /**
     * Normalizes and decodes the ticket number from the URL.
     *
     * @param raw raw ticket number value
     * @return decoded and validated ticket number
     */
    private String normalizeTicketNumber(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("ticketNumber is null");
        }

        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("ticketNumber is blank");
        }

        return URLDecoder.decode(trimmed, StandardCharsets.UTF_8);
    }

    /**
     * Builds a human-readable place description for the ticket.
     *
     * @param type venue type
     * @param t ticket
     * @return formatted place string
     */
    private String buildPlace(VenueType type, Ticket t) {
        if (type == null) return "";

        return switch (type) {
            case SEATED -> {
                String row = t.getRowNumber() == null ? "?" : String.valueOf(t.getRowNumber());
                String seat = t.getSeatNumber() == null ? "?" : String.valueOf(t.getSeatNumber());
                yield "Row " + row + ", Seat " + seat;
            }
            case SECTOR -> {
                String sector = t.getSectorName() == null ? "" : t.getSectorName();
                if (t.getSeatNumber() != null) {
                    yield sector + " - Seat " + t.getSeatNumber();
                }
                yield sector.isBlank() ? "Sector" : sector;
            }
            case STANDING -> "Standing";
        };
    }
}
