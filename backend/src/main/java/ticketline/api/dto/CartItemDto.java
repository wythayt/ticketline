package ticketline.api.dto;

import java.util.List;
import java.util.Map;

public record CartItemDto(
    Long id,
    Long merchId,
    String title,
    String place,
    String date,
    double price,
    int quantity,
    boolean unavailable,
    List<String> seats,     //only for SEATED
    Map<String, Integer> categories, //only for SECTOR
    String category, //only for MERCH
    String imageId, //only for MERCH
    String description //only for MERCH
) {
}
