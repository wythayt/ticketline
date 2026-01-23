package ticketline.api.mapper;

import org.springframework.stereotype.Component;
import ticketline.api.dto.event.PerformanceDto;
import ticketline.api.dto.search.PerformanceResultDto;

@Component
public class SearchMapper {

    /**
     * Maps a basic PerformanceDto to a PerformanceResultDto used for search results.
     * Fields that are not available in PerformanceDto (e.g. event name, venue type,
     * price information) are left null and can be enriched later if needed.
     *
     * @param dto the PerformanceDto to map
     * @return a PerformanceResultDto suitable for search result views
     */
    public PerformanceResultDto performanceDtoToResultDto(PerformanceDto dto) {
        if (dto == null) {
            return null;
        }

        PerformanceResultDto result = new PerformanceResultDto();

        result.setPerformanceId(dto.performanceId());
        result.setDate(dto.date());
        result.setTime(dto.time());
        result.setCity(dto.city());
        result.setVenue(dto.venue());

        // Not available at this stage – intentionally left null
        result.setEventName(null);
        result.setVenueType(null);
        result.setFromPrice(null);
        result.setAvailability(null);

        return result;
    }
}
