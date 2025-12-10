package ticketline.api.dto;

public record CartItemInfoDto(PerformanceDto performanceDto, int quantity, boolean unavailable) {}
