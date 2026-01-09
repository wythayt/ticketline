package ticketline.api.dto;

public record TicketQrPayloadDto(
    String ticketNumber,
    String eventTitle,
    String eventDateTime,
    String venue,
    String place
) {}
