package ticketline.application.impl;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import ticketline.api.dto.seatmap.SeatDto;
import ticketline.api.dto.seatmap.SeatMapDto;
import ticketline.api.dto.seatmap.SectorDto;
import ticketline.application.SeatMapService;
import ticketline.domain.model.seatmap.PerformanceSector;
import ticketline.domain.model.seatmap.VenueSeat;
import ticketline.domain.repository.SeatmapRepository;
import ticketline.infrastructure.Types.VenueType;
@PreAuthorize("permitAll()")
@Service
public class SeatmapServiceImpl implements SeatMapService {

    private final SeatmapRepository seatmapRepository;

    public SeatmapServiceImpl(SeatmapRepository seatmapRepository) {
        this.seatmapRepository = seatmapRepository;
    }

    @Override
    public SeatMapDto getSeatmap(long performanceId) {


        // SEATED LAYOUT
        var seats = seatmapRepository.findSeatsByPerformance(performanceId);
        if (seats != null && !seats.isEmpty()) {

            var seatDtos = seats.stream()
                .map(performanceSeat -> {
                    VenueSeat vs = performanceSeat.getSeat();
                    SeatDto dto = new SeatDto();
                    dto.id = performanceSeat.getPerformanceSeatId();
                    dto.row = vs.getRow();
                    dto.number = vs.getSeatNumber();
                    dto.category = vs.getCategory();
                    dto.price = performanceSeat.getPrice();
                    dto.booked = performanceSeat.isBooked();
                    return dto;
                })
                .toList();

            SeatMapDto dto = new SeatMapDto();
            dto.type = VenueType.SEATED;
            dto.seats = seatDtos;
            return dto;
        }



        //SECTOR LAYOUT
        var sectors = seatmapRepository.findSectorsByPerformance(performanceId);
        if (sectors != null && !sectors.isEmpty()) {

            var sectorDtos = sectors.stream()
                .map(performanceSector -> {
                    var venueSector = performanceSector.getSector();
                    var performance = performanceSector.getPerformance();

                    var dto = new SectorDto();
                    dto.sectorId = venueSector.getSectorId();
                    dto.name = venueSector.getName();
                    dto.category = venueSector.getCategory();
                    dto.available = performanceSector.getAvailable();
                    dto.price = performanceSector.getPrice();

                    if (performance != null
                        && venueSector.getName() != null
                        && "Standing Area".equalsIgnoreCase(venueSector.getName())) {
                        if (performance.getStandingAvailability() > 0) {
                            dto.available = performance.getStandingAvailability();
                        }
                        if (performance.getStandingPrice() != null) {
                            dto.price = performance.getStandingPrice();
                        }
                    }
                    return dto;
                })
                .toList();

            SeatMapDto dto = new SeatMapDto();
            dto.type = VenueType.SECTOR;
            dto.sectors = sectorDtos;
            return dto;
        }


        // STANDING LAYOUT
        Integer standing = seatmapRepository.getStandingAvailability(performanceId);

        SeatMapDto dto = new SeatMapDto();
        dto.type = VenueType.STANDING;
        dto.standingAvailable = standing;

        return dto;
    }


    @Override
    public void reserveSeat(long userId, long performanceId, long seatId) {

        boolean alreadyBooked = seatmapRepository.isSeatBooked(seatId);

        if (alreadyBooked) {
            throw new IllegalStateException("Seat already booked");
        }

        seatmapRepository.reserveSeat(seatId);
    }

    @Override
    public void buySeat(long userId, long performanceId, long seatId) {
        boolean alreadyBooked = seatmapRepository.isSeatBooked(seatId);

        if (alreadyBooked) {
            throw new IllegalStateException("Seat already booked");
        }

        seatmapRepository.buySeat(seatId);
    }

    @Override
    public void buySector(long userId, long performanceId, long sectorId, int quantity) {
        PerformanceSector perfSector = seatmapRepository.findPerformanceSector(performanceId, sectorId);

        if (perfSector == null) {
            throw new IllegalStateException("Sector not found");
        }

        if (perfSector.getAvailable() < quantity) {
            throw new IllegalStateException("Not enough seats in sector");
        }

        seatmapRepository.buySector(perfSector.getId(), quantity);
    }


    @Override
    public void buyStanding(long userId, long performanceId, int quantity) {
        int available = seatmapRepository.getStandingAvailability(performanceId);

        if (available < quantity) {
            throw new IllegalStateException("Not enough standing capacity");
        }

        int newAmount = available - quantity;
        seatmapRepository.updateStandingAvailability(performanceId, newAmount);

    }

    @Override
    public void releaseStanding(long userId, long performanceId, int quantity) {
        int available = seatmapRepository.getStandingAvailability(performanceId);
        int newAmount = available + quantity;

        seatmapRepository.updateStandingAvailability(performanceId, newAmount);
    }

    @Override
    public void releaseSeat(long userId, long performanceId, long seatId) {
        seatmapRepository.releaseSeat(seatId);
    }

    @Override
    public void releaseSector(long userId, long performanceId, long sectorId, int quantity) {
        PerformanceSector perfSector = seatmapRepository.findPerformanceSector(performanceId, sectorId);

        if (perfSector == null) {
            throw new IllegalStateException("Sector not found");
        }

        seatmapRepository.releaseSector(perfSector.getId(), quantity);
    }

    @Override
    public void reserveSector(long userId, long performanceId, long sectorId, int quantity) {
        PerformanceSector perfSector = seatmapRepository.findPerformanceSector(performanceId, sectorId);

        if (perfSector == null) {
            throw new IllegalStateException("Sector not found");
        }

        if (perfSector.getAvailable() < quantity) {
            throw new IllegalStateException("Not enough seats in sector");
        }

        seatmapRepository.reserveSector(perfSector.getId(), quantity);
    }

}
