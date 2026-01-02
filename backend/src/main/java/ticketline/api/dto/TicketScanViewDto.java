package ticketline.api.dto;

/**
 * DTO for ticket scan page/view.
 * Contains only data needed by the checker.
 */
public class TicketScanViewDto {

    /** Ticket number used in QR. */
    public String ticketNumber;

    /** Event (performance) title. */
    public String eventTitle;

    /** Date formatted for UI */
    public String date;

    /** Time formatted for UI  */
    public String time;

    /** Venue name (e.g. "Sample Venue"). */
    public String venue;

    /** City (optional). */
    public String city;

    /** Venue type (SEATED/SECTOR/STANDING). */
    public String venueType;

    /** Human-readable seat/sector info for the checker. */
    public String place;
}
