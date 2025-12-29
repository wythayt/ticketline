package ticketline.api.dto;

import ticketline.infrastructure.Types.VenueType;

/**
 * Data transfer object used as payload for ticket QR codes.
 *
 * The payload is serialized to JSON and embedded into a QR code.
 * Field usage depends on the {@link VenueType}.
 */
public class TicketQrPayloadDto {

    /**
     * Payload version.
     * Allows future backward-compatible changes
     * in QR payload structure.
     */
    public int v = 1;

    /** Unique ticket identifier. */
    public Long ticketId;

    /** Identifier of the related performance. */
    public Long performanceId;

    /** Venue type defining how seat information should be interpreted. */
    public VenueType type;

    // ---------- SEATED ----------

    /** Seat row number (used for seated venues). */
    public Integer row;

    /** Seat number within the row (used for seated venues). */
    public Integer seat;

    // ---------- SECTOR ----------

    /** Sector name (used for sector-based venues). */
    public String sector;

    // ---------- UNIVERSAL ----------

    /**
     * Human-readable seat/sector description.
     *
     * This value is intended for display purposes
     * (e.g. PDF, scanner UI) and should not be parsed.
     */
    public String display;
}
