package ticketline.application;

import ticketline.api.dto.seatmap.SeatMapDto;

public interface SeatMapService {

    SeatMapDto getSeatmap(long performanceId);

    void reserveSeat(long userId, long performanceId, long seatId);
    void releaseSeat(long userId, long performanceId, long seatId);

    void reserveSector(long userId, long performanceId, long sectorId, int quantity);

    void buyStanding(long userId, long performanceId, int quantity);

    void buySeat(long userId, long performanceId, long seatId);

    void buySector(long userId, long performanceId, long sectorId, int quantity);

}
