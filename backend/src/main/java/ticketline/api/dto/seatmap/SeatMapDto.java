package ticketline.api.dto.seatmap;

import ticketline.infrastructure.Types.VenueType;

import java.util.List;

public class SeatMapDto {

    public VenueType type;
    public List<SeatDto> seats;       // only for SEATED
    public List<SectorDto> sectors;   // only for SECTOR

    public Integer standingAvailable; // only for STANDING


}
