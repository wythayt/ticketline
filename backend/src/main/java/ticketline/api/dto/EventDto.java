package ticketline.api.dto;

import ticketline.infrastructure.Types.EventCategory;

public record EventDto(
   long id,
   String title,
   String description,
   String image,
   long duration,
   String organizationName,
   EventCategory category
) {}
