package ticketline.api.dto;

public record CartItemInfoDto(
    Long id,
    String title,
    String place,
    String date,
    double price,
    int quantity,
    boolean unavailable
) {}
