package ticketline.api.dto;

import java.util.List;

public record JournalTicketDto(
    Long id,
    String title,
    String place,
    String data,
    double price,
    int quantity,
    List<String> seats,
    String category,
    String type
) {
}
