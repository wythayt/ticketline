package ticketline.api.dto.search;

import ticketline.infrastructure.Types.EventCategory;

public class EventSearchDto {
    String name;
    EventCategory category;
    Integer durationMinutes;
    Integer durationToleranceMinutes;
    String keyword;
    String query;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public EventCategory getCategory() {
        return category;
    }

    public void setCategory(EventCategory category) {
        this.category = category;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public Integer getDurationToleranceMinutes() {
        return durationToleranceMinutes;
    }

    public void setDurationToleranceMinutes(Integer durationToleranceMinutes) {
        this.durationToleranceMinutes = durationToleranceMinutes;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }
}
