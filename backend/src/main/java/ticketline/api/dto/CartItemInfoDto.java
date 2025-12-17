package ticketline.api.dto;

import java.util.List;

public record CartItemInfoDto(
    Long id,
    String title,
    String place,
    String date,
    double price,
    int quantity,
    boolean unavailable,
    List<String> seats,     //only for SEATED
    String category         //only for SECTOR
) {
}
