package unittests.seatmap;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ticketline.BackendApplication;
import ticketline.api.dto.seatmap.SeatMapDto;
import ticketline.api.endpoint.SeatmapEndpoint;
import ticketline.application.SeatMapService;
import ticketline.infrastructure.Types.VenueType;
import ticketline.infrastructure.exception.unchecked.NotFoundException;
import ticketline.infrastructure.exception.unchecked.ValidationException;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = BackendApplication.class)
@AutoConfigureMockMvc(addFilters = false)
public class SeatmapEndpointTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    SeatMapService seatMapService;


    // GET /api/seatmap

    @Test
    void getSeatmap_success_returns200() throws Exception {

        SeatMapDto dto = new SeatMapDto();
        dto.type = VenueType.SEATED;

        when(seatMapService.getSeatmap(10L)).thenReturn(dto);

        mockMvc.perform(get("/api/seatmap")
                            .param("performanceId", "10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.type").value("SEATED"));
    }

    @Test
    void getSeatmap_notFound_returns404() throws Exception {

        doThrow(new NotFoundException("Performance not found"))
            .when(seatMapService).getSeatmap(anyLong());

        mockMvc.perform(get("/api/seatmap")
                            .param("performanceId", "999"))
            .andExpect(status().isNotFound());
    }

    // POST /api/seatmap/reserve-seat

    @Test
    void reserveSeat_success_returns200() throws Exception {

        mockMvc.perform(post("/api/seatmap/reserve-seat")
                            .param("userId", "1")
                            .param("performanceId", "10")
                            .param("seatId", "5"))
            .andExpect(status().isOk());
    }

    @Test
    void reserveSeat_validationError_returns422() throws Exception {

        doThrow(new ValidationException("seatId", "Seat already booked"))
            .when(seatMapService).reserveSeat(anyLong(), anyLong(), anyLong());

        mockMvc.perform(post("/api/seatmap/reserve-seat")
                            .param("userId", "1")
                            .param("performanceId", "10")
                            .param("seatId", "5"))
            .andExpect(status().isUnprocessableEntity());
    }

    // -----------------------------------
    // POST /api/seatmap/release-seat
    // -----------------------------------
    @Test
    void releaseSeat_success_returns200() throws Exception {

        mockMvc.perform(post("/api/seatmap/release-seat")
                            .param("userId", "1")
                            .param("performanceId", "10")
                            .param("seatId", "5"))
            .andExpect(status().isOk());
    }


    // POST /api/seatmap/reserve-sector

    @Test
    void reserveSector_success_returns200() throws Exception {

        mockMvc.perform(post("/api/seatmap/reserve-sector")
                            .param("userId", "1")
                            .param("performanceId", "10")
                            .param("sectorId", "3")
                            .param("quantity", "2"))
            .andExpect(status().isOk());
    }

    @Test
    void reserveSector_insufficient_returns422() throws Exception {

        doThrow(new ValidationException("quantity", "Not enough seats"))
            .when(seatMapService)
            .reserveSector(anyLong(), anyLong(), anyLong(), anyInt());

        mockMvc.perform(post("/api/seatmap/reserve-sector")
                            .param("userId", "1")
                            .param("performanceId", "10")
                            .param("sectorId", "3")
                            .param("quantity", "10"))
            .andExpect(status().isUnprocessableEntity());
    }

    // POST /api/seatmap/buy-seat

    @Test
    void buySeat_success_returns200() throws Exception {

        mockMvc.perform(post("/api/seatmap/buy-seat")
                            .param("userId", "1")
                            .param("performanceId", "10")
                            .param("seatId", "5"))
            .andExpect(status().isOk());
    }


    // POST /api/seatmap/buy-sector

    @Test
    void buySector_success_returns200() throws Exception {

        mockMvc.perform(post("/api/seatmap/buy-sector")
                            .param("userId", "1")
                            .param("performanceId", "10")
                            .param("sectorId", "3")
                            .param("quantity", "2"))
            .andExpect(status().isOk());
    }


    // POST /api/seatmap/buy-standing

    @Test
    void buyStanding_success_returns200() throws Exception {

        mockMvc.perform(post("/api/seatmap/buy-standing")
                            .param("userId", "1")
                            .param("performanceId", "10")
                            .param("quantity", "1"))
            .andExpect(status().isOk());
    }
}
