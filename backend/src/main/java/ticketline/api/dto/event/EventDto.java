package ticketline.api.dto.event;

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
