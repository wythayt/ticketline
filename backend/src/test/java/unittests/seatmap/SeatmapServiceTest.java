package unittests.seatmap;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ticketline.api.dto.seatmap.SeatDto;
import ticketline.api.dto.seatmap.SeatMapDto;
import ticketline.application.impl.SeatmapServiceImpl;
import ticketline.domain.model.seatmap.PerformanceSeat;
import ticketline.domain.model.seatmap.PerformanceSector;
import ticketline.domain.model.seatmap.VenueSeat;
import ticketline.domain.model.seatmap.VenueSector;
import ticketline.domain.repository.SeatmapRepository;
import ticketline.infrastructure.Types.VenueType;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SeatmapServiceTest {

    @Mock
    SeatmapRepository seatmapRepository;

    @InjectMocks
    SeatmapServiceImpl seatmapService;

    @Test
    @DisplayName("NF: get SEATED seatmap returns list of seats")
    void testGetSeatmap_SeatedLayout() {

        long performanceId = 10L;

        PerformanceSeat s1 = new PerformanceSeat();
        PerformanceSeat s2 = new PerformanceSeat();
        s1.setPerformanceSeatId(1L);
        s2.setPerformanceSeatId(2L);

        VenueSeat vs1 = new VenueSeat();
        vs1.setSeatId(1L);
        vs1.setRow(1);
        vs1.setSeatNumber(10);
        vs1.setCategory("A");

        s1.setSeat(vs1);
        s1.setBooked(false);
        s1.setPrice(50);

        VenueSeat vs2 = new VenueSeat();
        vs2.setSeatId(2L);
        vs2.setRow(1);
        vs2.setSeatNumber(11);
        vs2.setCategory("A");

        s2.setSeat(vs2);
        s2.setBooked(true);
        s2.setPrice(50);

        when(seatmapRepository.findSeatsByPerformance(performanceId))
            .thenReturn(List.of(s1, s2));

        // Act
        SeatMapDto dto = seatmapService.getSeatmap(performanceId);

        // Assert
        assertEquals(VenueType.SEATED, dto.type);
        assertEquals(2, dto.seats.size());

        SeatDto first = dto.seats.get(0);
        assertEquals(1, first.row);
        assertEquals(10, first.number);
        assertFalse(first.booked);

        SeatDto second = dto.seats.get(1);
        assertTrue(second.booked);
    }


    @Test
    @DisplayName("NF: get SECTOR seatmap returns list of sectors")
    void testGetSeatmap_SectorLayout() {

        long performanceId = 20L;

        var sector = new PerformanceSector();
        var venueSector = new VenueSector();

        venueSector.setSectorId(100L);
        venueSector.setName("Fan Zone");
        venueSector.setCategory("A");

        sector.setSector(venueSector);
        sector.setAvailable(120);
        sector.setPrice(99);

        when(seatmapRepository.findSectorsByPerformance(performanceId))
            .thenReturn(List.of(sector));

        SeatMapDto dto = seatmapService.getSeatmap(performanceId);

        assertEquals(VenueType.SECTOR, dto.type);
        assertEquals(1, dto.sectors.size());
        assertEquals(120, dto.sectors.get(0).available);
        assertEquals("Fan Zone", dto.sectors.get(0).name);
    }



    @Test
    @DisplayName("NF: get STANDING seatmap returns standing capacity")
    void testGetSeatmap_StandingLayout() {

        long performanceId = 30L;
        when(seatmapRepository.getStandingAvailability(performanceId))
            .thenReturn(500);

        SeatMapDto dto = seatmapService.getSeatmap(performanceId);

        assertEquals(VenueType.STANDING, dto.type);
        assertEquals(500, dto.standingAvailable);
    }



    @Test
    @DisplayName("NF: reserveSeat() should call repository and lock seat")
    void testReserveSeat() {
        long performanceId = 10;
        long seatId = 1;
        long userId = 77;

        seatmapService.reserveSeat(userId, performanceId, seatId);

        verify(seatmapRepository, times(1)).reserveSeat(seatId);
    }



    @Test
    @DisplayName("FF: reserveSeat should throw exception when seat is already booked")
    void testReserveSeatAlreadyBooked() {

        long seatId = 1L;

        doThrow(new IllegalStateException("Seat already booked"))
            .when(seatmapRepository).reserveSeat(seatId);

        assertThrows(IllegalStateException.class, () ->
            seatmapService.reserveSeat(50L, 10L, seatId)
        );
    }

    @Test
    @DisplayName("NF: buySeat() should call repository to mark seat as bought")
    void testBuySeat() {

        long userId = 99L;
        long performanceId = 10L;
        long seatId = 5L;

        // mock before business-logic
        when(seatmapRepository.isSeatBooked(seatId)).thenReturn(false);

        // act
        seatmapService.buySeat(userId, performanceId, seatId);

        // assert
        verify(seatmapRepository, times(1)).buySeat(seatId);
    }

    @Test
    @DisplayName("FF: buySeat() should throw exception when seat already booked")
    void testBuySeat_AlreadyBooked() {

        long seatId = 5L;

        when(seatmapRepository.isSeatBooked(seatId))
            .thenReturn(true);

        assertThrows(IllegalStateException.class, () ->
            seatmapService.buySeat(99L, 10L, seatId)
        );
    }

    @Test
    @DisplayName("NF: buySector() should call repository to reserve sector quantity")
    void testBuySector() {

        long userId = 50L;
        long performanceId = 20L;
        long sectorId = 7L;
        int qty = 3;

        // mock
        PerformanceSector perf = new PerformanceSector();
        perf.setId(42L);
        perf.setAvailable(10);

        when(seatmapRepository.findPerformanceSector(performanceId, sectorId))
            .thenReturn(perf);


        seatmapService.buySector(userId, performanceId, sectorId, qty);

        // assert
        verify(seatmapRepository, times(1))
            .buySector(42L, qty);

    }

    @Test
    @DisplayName("FF: buySector() should throw exception when quantity not available")
    void testBuySector_NotEnoughSeats() {

        long performanceId = 20L;
        long sectorId = 7L;

        PerformanceSector perf = new PerformanceSector();
        perf.setAvailable(5);

        when(seatmapRepository.findPerformanceSector(performanceId, sectorId))
            .thenReturn(perf);

        assertThrows(IllegalStateException.class, () ->
            seatmapService.buySector(50L, 20L, sectorId, 10)
        );
    }

    @Test
    @DisplayName("NF: buyStanding() should reduce standing availability")
    void testBuyStanding() {

        long performanceId = 30L;
        int qty = 5;

        when(seatmapRepository.getStandingAvailability(performanceId))
            .thenReturn(100);

        seatmapService.buyStanding(99L, performanceId, qty);

        verify(seatmapRepository, times(1))
            .updateStandingAvailability(performanceId, 95); // 100 - 5
    }


    @Test
    @DisplayName("FF: buyStanding() should throw when not enough standing capacity")
    void testBuyStanding_NotEnough() {

        long performanceId = 30L;
        int qty = 200;

        when(seatmapRepository.getStandingAvailability(performanceId))
            .thenReturn(100);

        assertThrows(IllegalStateException.class, () ->
            seatmapService.buyStanding(99L, performanceId, qty)
        );
    }


    @Test
    @DisplayName("NF: releaseSeat() should call repository to unlock seat")
    void testReleaseSeat() {

        long userId = 77L;
        long performanceId = 10L;
        long seatId = 5L;

        seatmapService.releaseSeat(userId, performanceId, seatId);

        verify(seatmapRepository, times(1)).releaseSeat(seatId);
    }


    @Test
    @DisplayName("FF: releaseSeat() should propagate exception from repository")
    void testReleaseSeat_Exception() {

        long seatId = 5L;

        doThrow(new IllegalStateException("Cannot release"))
            .when(seatmapRepository)
            .releaseSeat(seatId);

        assertThrows(IllegalStateException.class, () ->
            seatmapService.releaseSeat(77L, 10L, seatId)
        );
    }


    @Test
    @DisplayName("NF: reserveSector() should reserve quantity when available")
    void testReserveSector() {

        long userId = 10L;
        long performanceId = 20L;
        long sectorId = 3L;
        int qty = 4;

        PerformanceSector perfSector = new PerformanceSector();
        perfSector.setId(55L);
        perfSector.setAvailable(10);

        when(seatmapRepository.findPerformanceSector(performanceId, sectorId))
            .thenReturn(perfSector);

        seatmapService.reserveSector(userId, performanceId, sectorId, qty);

        verify(seatmapRepository, times(1)).reserveSector(55L, qty);
    }


    @Test
    @DisplayName("FF: reserveSector() should throw when sector not found")
    void testReserveSector_SectorNotFound() {

        when(seatmapRepository.findPerformanceSector(20L, 3L))
            .thenReturn(null);

        assertThrows(IllegalStateException.class, () ->
            seatmapService.reserveSector(10L, 20L, 3L, 5)
        );
    }



    @Test
    @DisplayName("FF: reserveSector() should throw when not enough availability")
    void testReserveSector_NotEnoughAvailable() {

        PerformanceSector perfSector = new PerformanceSector();
        perfSector.setAvailable(3); // less than trying to be reserved

        when(seatmapRepository.findPerformanceSector(20L, 3L))
            .thenReturn(perfSector);

        assertThrows(IllegalStateException.class, () ->
            seatmapService.reserveSector(10L, 20L, 3L, 5)
        );
    }

}
