package ticketline.api.dto.search;

import java.time.LocalDate;
import java.time.LocalTime;

public class PerformanceSearchDto {
    String eventName;
    String city;
    String venue;

    LocalDate date;
    Integer dateToleranceDays;

    LocalTime time;
    Integer timeToleranceMinutes;
    String query;

    private Double minPrice;
    private Double maxPrice;


    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Integer getDateToleranceDays() {
        return dateToleranceDays;
    }

    public void setDateToleranceDays(Integer dateToleranceDays) {
        this.dateToleranceDays = dateToleranceDays;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public Integer getTimeToleranceMinutes() {
        return timeToleranceMinutes;
    }

    public void setTimeToleranceMinutes(Integer timeToleranceMinutes) {
        this.timeToleranceMinutes = timeToleranceMinutes;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public Double getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(Double minPrice) {
        this.minPrice = minPrice;
    }

    public Double getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(Double maxPrice) {
        this.maxPrice = maxPrice;
    }
}
