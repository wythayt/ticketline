package ticketline.api.dto;

public record EventDto(
   long id,
   String title,
   String description,
   String image,
   long duration,
   String organizationName
) {}
