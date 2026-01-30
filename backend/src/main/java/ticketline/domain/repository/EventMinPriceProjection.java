package ticketline.domain.repository;

/**
 * Projection interface for retrieving the minimum price of tickets for an event.
 */
public interface EventMinPriceProjection {
    /** Gets the event ID. */
    Long getEventId();

    /** Gets the minimum ticket price for the event. */
    Double getMinPrice();
}
