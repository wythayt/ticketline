package unittests.search;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import ticketline.BackendApplication;
import ticketline.api.dto.EventDto;
import ticketline.api.dto.search.*;
import ticketline.api.endpoint.SearchEndpoint;
import ticketline.application.SearchService;
import ticketline.infrastructure.Types.EventCategory;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest(classes = BackendApplication.class)
@ActiveProfiles("test")
@AutoConfigureMockMvc(addFilters = false)
class SearchEndpointTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @MockBean SearchService searchService;

    // GET /organizations

    @Test
    void searchOrganizations_returns200AndJsonArray() throws Exception {
        when(searchService.searchOrganizations("live"))
            .thenReturn(List.of(new OrganizationResultDto("Live Nation")));

        mockMvc.perform(get("/api/search/organizations")
                            .param("query", "live"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$[0].organizationName").value("Live Nation"));

        verify(searchService).searchOrganizations("live");
    }

    @Test
    void searchOrganizations_withoutQuery_returns200AndEmptyArray() throws Exception {
        when(searchService.searchOrganizations(null)).thenReturn(List.of());

        mockMvc.perform(get("/api/search/organizations"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(0));

        verify(searchService).searchOrganizations(null);
    }

    // GET /events/category?category=...

    @Test
    void filterEventsByCategory_returns200AndJsonArray() throws Exception {
        when(searchService.filterEventsByCategory(EventCategory.CONCERT))
            .thenReturn(List.of(new EventDto(1L, "Rock", "Desc", "img", 90, "Org")));

        mockMvc.perform(get("/api/search/events/category")
                            .param("category", "CONCERT"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].title").value("Rock"));

        verify(searchService).filterEventsByCategory(EventCategory.CONCERT);
    }


    @Test
    void filterEventsByCategory_invalidEnum_returns400() throws Exception {
        mockMvc.perform(get("/api/search/events/category")
                            .param("category", "NOT_A_CATEGORY"))
            .andExpect(status().isBadRequest());
    }


    // GET /organizations/{organizationName}/events

    @Test
    void getEventsByOrganization_returns200AndJsonArray() throws Exception {
        when(searchService.getEventsByOrganization("Org"))
            .thenReturn(List.of(new EventDto(1L, "Rock", "Desc", "img", 90, "Org")));

        mockMvc.perform(get("/api/search/organizations/Org/events"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].title").value("Rock"));

        verify(searchService).getEventsByOrganization("Org");
    }

    @Test
    void getEventsByOrganization_blankOrganizationName_returns404() throws Exception {
        // path variable cannot be empty, normal is 404
        mockMvc.perform(get("/api/search/organizations//events"))
            .andExpect(status().is4xxClientError());
    }

    // GET /locations
    @Test
    void searchLocations_returns200AndJsonArray() throws Exception {
        when(searchService.searchLocations("Vienna", "Stad"))
            .thenReturn(List.of(new LocationResultDto("Vienna", "Stadthalle")));

        mockMvc.perform(get("/api/search/locations")
                            .param("city", "Vienna")
                            .param("venue", "Stad"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].city").value("Vienna"))
            .andExpect(jsonPath("$[0].venue").value("Stadthalle"));

        verify(searchService).searchLocations("Vienna", "Stad");
    }

    @Test
    void searchLocations_withoutParams_returns200() throws Exception {
        when(searchService.searchLocations(null, null)).thenReturn(List.of());

        mockMvc.perform(get("/api/search/locations"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());

        verify(searchService).searchLocations(null, null);
    }

    // GET /locations/performances?city&venue

    @Test
    void getPerformancesByLocation_returns200() throws Exception {
        PerformanceResultDto dto = new PerformanceResultDto();
        dto.setPerformanceId(1L);
        dto.setCity("Vienna");
        dto.setVenue("Stadthalle");

        when(searchService.getPerformancesByLocation("Vienna", "Stadthalle"))
            .thenReturn(List.of(dto));

        mockMvc.perform(get("/api/search/locations/performances")
                            .param("city", "Vienna")
                            .param("venue", "Stadthalle"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].performanceId").value(1));

        verify(searchService).getPerformancesByLocation("Vienna", "Stadthalle");
    }

    @Test
    void getPerformancesByLocation_missingVenue_returns400() throws Exception {
        mockMvc.perform(get("/api/search/locations/performances")
                            .param("city", "Vienna"))
            .andExpect(status().isBadRequest());
    }



    // POST /events  (EventSearchDto in body)
    @Test
    void searchEvents_postCriteria_returns200AndJsonArray() throws Exception {
        EventSearchDto criteria = new EventSearchDto();
        criteria.setQuery("rock");
        criteria.setCategory(EventCategory.CONCERT);

        when(searchService.searchEvents(any(EventSearchDto.class)))
            .thenReturn(List.of(new EventDto(1L, "Rock", "Desc", "img", 90, "Org")));

        mockMvc.perform(post("/api/search/events")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(criteria)))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$[0].title").value("Rock"));

        verify(searchService).searchEvents(any(EventSearchDto.class));
    }

    @Test
    void searchEvents_invalidJson_returns400() throws Exception {
        mockMvc.perform(post("/api/search/events")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{not-valid-json"))
            .andExpect(status().isBadRequest());
    }


    // GET /events/{eventId}/performances

    @Test
    void getPerformancesByEvent_returns200() throws Exception {
        PerformanceResultDto dto = new PerformanceResultDto();
        dto.setPerformanceId(10L);

        when(searchService.getPerformancesByEvent(5L)).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/search/events/5/performances"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].performanceId").value(10));

        verify(searchService).getPerformancesByEvent(5L);
    }

    @Test
    void getPerformancesByEvent_nonNumericId_returns400() throws Exception {
        mockMvc.perform(get("/api/search/events/abc/performances"))
            .andExpect(status().isBadRequest());
    }


    // POST /performances  (PerformanceSearchDto in body)
    @Test
    void searchPerformances_postCriteria_returns200() throws Exception {
        PerformanceSearchDto criteria = new PerformanceSearchDto();
        criteria.setQuery("vien");

        PerformanceResultDto dto = new PerformanceResultDto();
        dto.setPerformanceId(1L);

        when(searchService.searchPerformances(any(PerformanceSearchDto.class)))
            .thenReturn(List.of(dto));

        mockMvc.perform(post("/api/search/performances")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(criteria)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].performanceId").value(1));

        verify(searchService).searchPerformances(any(PerformanceSearchDto.class));
    }

    @Test
    void searchPerformances_invalidJson_returns400() throws Exception {
        mockMvc.perform(post("/api/search/performances")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{oops"))
            .andExpect(status().isBadRequest());
    }


    // GET /performances/price?minPrice&maxPrice
    // -------------------------

    @Test
    void filterPerformancesByPrice_returns200() throws Exception {
        PerformanceResultDto dto = new PerformanceResultDto();
        dto.setPerformanceId(1L);

        when(searchService.filterPerformancesByPrice(10.0, 50.0))
            .thenReturn(List.of(dto));

        mockMvc.perform(get("/api/search/performances/price")
                            .param("minPrice", "10")
                            .param("maxPrice", "50"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].performanceId").value(1));

        verify(searchService).filterPerformancesByPrice(10.0, 50.0);
    }

    @Test
    void filterPerformancesByPrice_invalidNumber_returns400() throws Exception {
        mockMvc.perform(get("/api/search/performances/price")
                            .param("minPrice", "abc")
                            .param("maxPrice", "50"))
            .andExpect(status().isBadRequest());
    }

}
