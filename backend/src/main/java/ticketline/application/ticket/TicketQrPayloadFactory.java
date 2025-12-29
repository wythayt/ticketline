package ticketline.application.ticket;

import org.springframework.stereotype.Component;
import ticketline.api.dto.TicketQrPayloadDto;
import ticketline.infrastructure.Types.VenueType;

/**
 * Factory responsible for building QR payloads for tickets.
 *
 * Creates venue-specific payloads that are later serialized
 * and encoded into QR codes.
 */
@Component
public class TicketQrPayloadFactory {

    /**
     * Creates a QR payload for a seated ticket.
     *
     * @param ticketId      ticket identifier
     * @param performanceId performance identifier
     * @param row           seat row number
     * @param seat          seat number
     * @return QR payload for seated venue
     */
    public TicketQrPayloadDto forSeated(
        Long ticketId,
        Long performanceId,
        int row,
        int seat
    ) {
        TicketQrPayloadDto p = base(ticketId, performanceId, VenueType.SEATED);
        p.row = row;
        p.seat = seat;
        p.display = "Row " + row + ", Seat " + seat;
        return p;
    }

    /**
     * Creates a QR payload for a sector-based ticket.
     *
     * @param ticketId           ticket identifier
     * @param performanceId      performance identifier
     * @param sectorName         sector name
     * @param seatNumberOrNull   optional seat number (may be {@code null})
     * @return QR payload for sector venue
     */
    public TicketQrPayloadDto forSector(
        Long ticketId,
        Long performanceId,
        String sectorName,
        Integer seatNumberOrNull
    ) {
        TicketQrPayloadDto p = base(ticketId, performanceId, VenueType.SECTOR);
        p.sector = sectorName;
        p.seat = seatNumberOrNull;
        p.display = (seatNumberOrNull != null)
            ? (sectorName + " - Seat " + seatNumberOrNull)
            : sectorName;
        return p;
    }

    /**
     * Creates a QR payload for a standing ticket.
     *
     * @param ticketId      ticket identifier
     * @param performanceId performance identifier
     * @return QR payload for standing venue
     */
    public TicketQrPayloadDto forStanding(
        Long ticketId,
        Long performanceId
    ) {
        TicketQrPayloadDto p = base(ticketId, performanceId, VenueType.STANDING);
        p.display = "Standing";
        return p;
    }

    /**
     * Creates a base QR payload with common fields populated.
     *
     * @param ticketId      ticket identifier
     * @param performanceId performance identifier
     * @param type          venue type
     * @return base QR payload
     */
    private TicketQrPayloadDto base(
        Long ticketId,
        Long performanceId,
        VenueType type
    ) {
        TicketQrPayloadDto p = new TicketQrPayloadDto();
        p.ticketId = ticketId;
        p.performanceId = performanceId;
        p.type = type;
        return p;
    }
}
