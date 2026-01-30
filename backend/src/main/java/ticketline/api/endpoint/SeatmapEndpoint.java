package ticketline.api.endpoint;

import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.seatmap.SeatMapDto;
import ticketline.application.SeatMapService;

/**
 * REST endpoint for seatmap operations and reservations.
 */
@RestController
@RequestMapping("/api/seatmap")
public class SeatmapEndpoint {

    private final SeatMapService seatmapService;

    public SeatmapEndpoint(SeatMapService seatmapService) {
        this.seatmapService = seatmapService;
    }

    /**
     * Simple ping endpoint to verify seatmap backend connectivity.
     *
     * @return pong string
     */
    @GetMapping("/ping")
    public String ping() {
        return "pong";
    }

    /**
     * Returns seatmap for a given performance.
     */
    @GetMapping
    public SeatMapDto getSeatmap(@RequestParam("performanceId") long performanceId) {
        return seatmapService.getSeatmap(performanceId);
    }

    /**
     * Reserves a specific seat (SEATED layout only).
     */
    @PostMapping("/reserve-seat")
    public void reserveSeat(
        @RequestParam("userId") long userId,
        @RequestParam("performanceId") long performanceId,
        @RequestParam("seatId") long seatId
    ) {
        seatmapService.reserveSeat(userId, performanceId, seatId);
    }

    /**
     * Releases a previously reserved seat.
     */
    @PostMapping("/release-seat")
    public void releaseSeat(
        @RequestParam("userId") long userId,
        @RequestParam("performanceId") long performanceId,
        @RequestParam("seatId") long seatId
    ) {
        seatmapService.releaseSeat(userId, performanceId, seatId);
    }

    /**
     * Reserves seats in a sector (SECTOR layout only).
     */
    @PostMapping("/reserve-sector")
    public void reserveSector(
        @RequestParam("userId") long userId,
        @RequestParam("performanceId") long performanceId,
        @RequestParam("sectorId") long sectorId,
        @RequestParam("quantity") int quantity
    ) {
        seatmapService.reserveSector(userId, performanceId, sectorId, quantity);
    }

    /**
     * Buys standing tickets.
     */
    @PostMapping("/buy-standing")
    public void buyStanding(
        @RequestParam("userId") long userId,
        @RequestParam("performanceId") long performanceId,
        @RequestParam("quantity") int quantity
    ) {
        seatmapService.buyStanding(userId, performanceId, quantity);
    }

    /**
     * Buys a specific seat (SEATED layout only).
     */
    @PostMapping("/buy-seat")
    public void buySeat(
        @RequestParam("userId") long userId,
        @RequestParam("performanceId") long performanceId,
        @RequestParam("seatId") long seatId
    ) {
        seatmapService.buySeat(userId, performanceId, seatId);
    }

    /**
     * Buys seats in a sector (SECTOR layout only).
     */
    @PostMapping("/buy-sector")
    public void buySector(
        @RequestParam("userId") long userId,
        @RequestParam("performanceId") long performanceId,
        @RequestParam("sectorId") long sectorId,
        @RequestParam("quantity") int quantity
    ) {
        seatmapService.buySector(userId, performanceId, sectorId, quantity);
    }

}
