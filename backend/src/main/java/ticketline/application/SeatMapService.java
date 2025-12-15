package ticketline.application;

import ticketline.api.dto.seatmap.SeatMapDto;

/**
 * Service responsible for retrieving seat maps for performances and handling seat,
 * sector, and standing ticket reservations and purchases.
 *
 * All operations in this service must ensure:
 *  - consistency of reservation and purchase states,
 *  - validation of user existence,
 *  - validation of performance existence and availability,
 *  - proper handling of concurrent access to seats and sectors.
 */
public interface SeatMapService {

    /**
     * Retrieves the full seat map for a given performance.
     * This includes seats, standing places, and sectors (if applicable).
     *
     * @param performanceId ID of the performance for which the seat map should be returned.
     * @return a {@link SeatMapDto} representing the complete seat layout and availability.
     */
    SeatMapDto getSeatmap(long performanceId);

    /**
     * Reserves a specific seat for a user for a given performance.
     * The seat must be available; otherwise, the operation should fail.
     *
     * @param userId ID of the user making the reservation.
     * @param performanceId ID of the performance.
     * @param seatId ID of the seat to reserve.
     */
    void reserveSeat(long userId, long performanceId, long seatId);

    /**
     * Releases a previously reserved seat.
     * This is typically used when a user cancels a reservation or times out.
     *
     * @param userId ID of the user releasing the seat.
     * @param performanceId ID of the performance.
     * @param seatId ID of the reserved seat.
     */
    void releaseSeat(long userId, long performanceId, long seatId);

    /**
     * Reserves a number of places within a sector.
     * The sector must have enough remaining capacity to fulfill the request.
     *
     * @param userId ID of the user reserving sector tickets.
     * @param performanceId ID of the performance.
     * @param sectorId ID of the sector to reserve places in.
     * @param quantity number of places to reserve.
     */
    void reserveSector(long userId, long performanceId, long sectorId, int quantity);

    /**
     * Releases a number of reserved places within a sector.
     * The sector must have enough reserved places to fulfill the release request.
     *
     * @param userId ID of the user releasing sector tickets.
     * @param performanceId ID of the performance.
     * @param sectorId ID of the sector to release places from.
     * @param quantity number of places to release.
     */
    void releaseSector(long userId, long performanceId, long sectorId, int quantity);

    /**
     * Purchases a number of standing tickets for a performance.
     * The performance must support standing availability and have enough capacity.
     *
     * @param userId ID of the user purchasing standing tickets.
     * @param performanceId ID of the performance.
     * @param quantity number of standing tickets to purchase.
     */
    void buyStanding(long userId, long performanceId, int quantity);

    /**
     * Releases a number of standing tickets previously reserved by the user.
     *
     * @param userId ID of the user releasing standing tickets.
     * @param performanceId ID of the performance.
     * @param quantity number of standing tickets to release.
     */
    void releaseStanding(long userId, long performanceId, int quantity);

    /**
     * Purchases a specific seat (immediately without prior reservation or converting one).
     * The seat must be available at the moment of purchase.
     *
     * @param userId ID of the user purchasing the seat.
     * @param performanceId ID of the performance.
     * @param seatId ID of the seat to purchase.
     */
    void buySeat(long userId, long performanceId, long seatId);

    /**
     * Purchases a number of places within a sector.
     * The sector must have enough available capacity.
     *
     * @param userId ID of the user purchasing sector tickets.
     * @param performanceId ID of the performance.
     * @param sectorId ID of the sector.
     * @param quantity number of sector tickets to purchase.
     */
    void buySector(long userId, long performanceId, long sectorId, int quantity);
}
