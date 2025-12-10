package ticketline.api.endpoint;

import org.springframework.web.bind.annotation.*;
import ticketline.api.dto.seatmap.SeatMapDto;
import ticketline.application.SeatMapService;

@RestController
@RequestMapping("/api/seatmap")
public class SeatmapEndpoint {

    private final SeatMapService seatmapService;

    public SeatmapEndpoint(SeatMapService seatmapService) {
        this.seatmapService = seatmapService;
    }

    @GetMapping("/ping")
    public String ping() {
        return "pong";
    }
    /**
     * Returns seatmap for a given performance.
     */
    @GetMapping
    public SeatMapDto getSeatmap(@RequestParam long performanceId) {
        return seatmapService.getSeatmap(performanceId);
    }

    /**
     * Reserves a specific seat (SEATED layout only).
     */
    @PostMapping("/reserve-seat")
    public void reserveSeat(
        @RequestParam long userId,
        @RequestParam long performanceId,
        @RequestParam long seatId
    ) {
        seatmapService.reserveSeat(userId, performanceId, seatId);
    }

    /**
     * Releases a previously reserved seat.
     */
    @PostMapping("/release-seat")
    public void releaseSeat(
        @RequestParam long userId,
        @RequestParam long performanceId,
        @RequestParam long seatId
    ) {
        seatmapService.releaseSeat(userId, performanceId, seatId);
    }

    /**
     * Reserves seats in a sector (SECTOR layout only).
     */
    @PostMapping("/reserve-sector")
    public void reserveSector(
        @RequestParam long userId,
        @RequestParam long performanceId,
        @RequestParam long sectorId,
        @RequestParam int quantity
    ) {
        seatmapService.reserveSector(userId, performanceId, sectorId, quantity);
    }

    /**
     * Buys standing tickets.
     */
    @PostMapping("/buy-standing")
    public void buyStanding(
        @RequestParam long userId,
        @RequestParam long performanceId,
        @RequestParam int quantity
    ) {
        seatmapService.buyStanding(userId, performanceId, quantity);
    }

    @PostMapping("/buy-seat")
    public void buySeat(
        @RequestParam long userId,
        @RequestParam long performanceId,
        @RequestParam long seatId
    ) {
        seatmapService.buySeat(userId, performanceId, seatId);
    }

    @PostMapping("/buy-sector")
    public void buySector(
        @RequestParam long userId,
        @RequestParam long performanceId,
        @RequestParam long sectorId,
        @RequestParam int quantity
    ) {
        seatmapService.buySector(userId, performanceId, sectorId, quantity);
    }

}
