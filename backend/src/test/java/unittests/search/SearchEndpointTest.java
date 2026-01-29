package unittests.search;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import ticketline.BackendApplication;
import ticketline.api.dto.event.EventDto;
import ticketline.api.dto.search.*;
import ticketline.application.SearchService;
import ticketline.infrastructure.Types.EventCategory;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

    @Test
    void searchOrganizations_returns200AndJsonArray() throws Exception {
        when(searchService.searchOrganizations("live"))
            .thenReturn(List.of(new OrganizationResultDto("Live Nation")));

        mockMvc.perform(get("/api/search/organizations").param("query", "live"))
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

    @Test
    void filterEventsByCategory_returns200AndJsonArray() throws Exception {
        when(searchService.filterEventsByCategory(EventCategory.CONCERT))
            .thenReturn(List.of(new EventDto(1L, "Rock", "Desc", "img", 90L, "Org", EventCategory.CONCERT)));

        mockMvc.perform(get("/api/search/events/category").param("category", "CONCERT"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].title").value("Rock"));

        verify(searchService).filterEventsByCategory(EventCategory.CONCERT);
    }

    @Test
    void filterEventsByCategory_invalidEnum_returns400() throws Exception {
        mockMvc.perform(get("/api/search/events/category").param("category", "NOT_A_CATEGORY"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void getEventsByOrganization_returns200AndJsonArray() throws Exception {
        when(searchService.getEventsByOrganization("Org"))
            .thenReturn(List.of(new EventDto(1L, "Rock", "Desc", "img", 90L, "Org", EventCategory.CONCERT)));

        mockMvc.perform(get("/api/search/organizations/Org/events"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].title").value("Rock"));

        verify(searchService).getEventsByOrganization("Org");
    }

    @Test
    void getEventsByOrganization_blankOrganizationName_returns4xx() throws Exception {
        mockMvc.perform(get("/api/search/organizations//events"))
            .andExpect(status().is4xxClientError());
    }

    @Test
    void searchLocations_returns200AndJsonArray() throws Exception {
        when(searchService.searchLocations("Vienna", "Stad"))
            .thenReturn(List.of(new LocationResultDto("Vienna", "Stadthalle")));

        mockMvc.perform(get("/api/search/locations").param("city", "Vienna").param("venue", "Stad"))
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
        mockMvc.perform(get("/api/search/locations/performances").param("city", "Vienna"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void searchEvents_postCriteria_returns200AndJsonPage_andBindsPageable() throws Exception {
        EventSearchDto criteria = new EventSearchDto();
        criteria.setQuery("rock");
        criteria.setCategory(EventCategory.CONCERT);

        EventSearchResultDto dto = new EventSearchResultDto();
        dto.setId(1L);
        dto.setTitle("Rock");
        dto.setDescription("Desc");
        dto.setImage("img");
        dto.setOrganizationName("Org");
        dto.setCategory(EventCategory.CONCERT);
        dto.setFromPrice(20.0);

        Pageable pageable = PageRequest.of(0, 12);

        when(searchService.searchEvents(any(EventSearchDto.class), any(Pageable.class)))
            .thenReturn(new PageImpl<>(List.of(dto), pageable, 1));

        mockMvc.perform(post("/api/search/events")
                .param("page", "0")
                .param("size", "12")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(criteria)))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.content[0].title").value("Rock"))
            .andExpect(jsonPath("$.content[0].fromPrice").value(20.0))
            .andExpect(jsonPath("$.totalElements").value(1));

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(searchService).searchEvents(any(EventSearchDto.class), pageableCaptor.capture());
        assertEquals(0, pageableCaptor.getValue().getPageNumber());
        assertEquals(12, pageableCaptor.getValue().getPageSize());
    }

    @Test
    void searchEvents_withoutPageParams_usesDefaults() throws Exception {
        EventSearchDto criteria = new EventSearchDto();
        criteria.setQuery("rock");

        Pageable pageable = PageRequest.of(0, 12);

        when(searchService.searchEvents(any(EventSearchDto.class), any(Pageable.class)))
            .thenReturn(new PageImpl<>(List.of(), pageable, 0));

        mockMvc.perform(post("/api/search/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(criteria)))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(searchService).searchEvents(any(EventSearchDto.class), pageableCaptor.capture());
        assertEquals(0, pageableCaptor.getValue().getPageNumber());
        assertEquals(12, pageableCaptor.getValue().getPageSize());
    }

    @Test
    void searchEvents_invalidJson_returns400() throws Exception {
        mockMvc.perform(post("/api/search/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{not-valid-json"))
            .andExpect(status().isBadRequest());
    }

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

    @Test
    void searchPerformances_postCriteria_returns200AndJsonPage_andBindsPageable() throws Exception {
        PerformanceSearchDto criteria = new PerformanceSearchDto();
        criteria.setQuery("vien");

        PerformanceResultDto dto = new PerformanceResultDto();
        dto.setPerformanceId(1L);

        Pageable pageable = PageRequest.of(0, 12);

        when(searchService.searchPerformances(any(PerformanceSearchDto.class), any(Pageable.class)))
            .thenReturn(new PageImpl<>(List.of(dto), pageable, 1));

        mockMvc.perform(post("/api/search/performances")
                .param("page", "0")
                .param("size", "12")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(criteria)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].performanceId").value(1))
            .andExpect(jsonPath("$.totalElements").value(1));

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(searchService).searchPerformances(any(PerformanceSearchDto.class), pageableCaptor.capture());
        assertEquals(0, pageableCaptor.getValue().getPageNumber());
        assertEquals(12, pageableCaptor.getValue().getPageSize());
    }

    @Test
    void searchPerformances_withoutPageParams_usesDefaults() throws Exception {
        PerformanceSearchDto criteria = new PerformanceSearchDto();
        criteria.setQuery("vien");

        Pageable pageable = PageRequest.of(0, 12);

        when(searchService.searchPerformances(any(PerformanceSearchDto.class), any(Pageable.class)))
            .thenReturn(new PageImpl<>(List.of(), pageable, 0));

        mockMvc.perform(post("/api/search/performances")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(criteria)))
            .andExpect(status().isOk());

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(searchService).searchPerformances(any(PerformanceSearchDto.class), pageableCaptor.capture());
        assertEquals(0, pageableCaptor.getValue().getPageNumber());
        assertEquals(12, pageableCaptor.getValue().getPageSize());
    }

    @Test
    void searchPerformances_invalidJson_returns400() throws Exception {
        mockMvc.perform(post("/api/search/performances")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{oops"))
            .andExpect(status().isBadRequest());
    }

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

    @Test
    void performancesByEventIds_endpointExists_returns200() throws Exception {
        PerformancesByEventIdsRequest req = new PerformancesByEventIdsRequest();
        req.setEventIds(List.of(10L, 20L));
        req.setDate("2026-01-18");
        req.setTime("19:30");
        req.setCity("Vienna");
        req.setVenue("Stadthalle");
        req.setMinPrice(10.0);
        req.setMaxPrice(99.0);

        PerformanceResultDto dto = new PerformanceResultDto();
        dto.setPerformanceId(777L);
        dto.setEventName("Festival Live");
        dto.setDate(LocalDate.of(2026, 1, 18));
        dto.setTime(LocalTime.of(19, 30));
        dto.setCity("Vienna");
        dto.setVenue("Stadthalle");
        dto.setFromPrice(55.0);
        dto.setAvailability(123);

        when(searchService.performancesByEventIds(any())).thenReturn(List.of(dto));

        mockMvc.perform(post("/api/search/performances/by-event-ids")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$[0].performanceId").value(777))
            .andExpect(jsonPath("$[0].eventName").value("Festival Live"));

        verify(searchService, times(1)).performancesByEventIds(any(PerformancesByEventIdsRequest.class));
    }

    @Test
    void performancesByEventIds_requestBodyIsBoundCorrectly() throws Exception {
        PerformancesByEventIdsRequest req = new PerformancesByEventIdsRequest();
        req.setEventIds(List.of(1L, 2L, 3L));

        when(searchService.performancesByEventIds(any())).thenReturn(List.of());

        mockMvc.perform(post("/api/search/performances/by-event-ids")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isOk());

        ArgumentCaptor<PerformancesByEventIdsRequest> captor = ArgumentCaptor.forClass(PerformancesByEventIdsRequest.class);
        verify(searchService).performancesByEventIds(captor.capture());

        assertEquals(List.of(1L, 2L, 3L), captor.getValue().getEventIds());
    }
}
