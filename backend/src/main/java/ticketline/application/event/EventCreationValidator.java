package ticketline.application.event;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import ticketline.api.dto.event.EventCreationDto;
import ticketline.api.dto.event.PerformanceCreationDto;
import ticketline.infrastructure.Types.EventCategory;
import ticketline.infrastructure.exception.unchecked.ValidationException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Locale;
import java.util.Set;

@Component
public class EventCreationValidator {
    private static final long MAX_IMAGE_SIZE_BYTES = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
        "image/jpeg",
        "image/png"
    );

    public void validateEventCreation(EventCreationDto dto) {
        if (dto == null) {
            throw new ValidationException("Event cannot be null");
        }

        String title = dto.title();
        if (isBlank(title)) {
            throw new ValidationException("Event title cannot be empty");
        }
        if (title.length() > 150) {
            throw new ValidationException("Event title is too long");
        }

        String description = dto.description();
        if (description != null && description.length() > 300) {
            throw new ValidationException("Event description is too long");
        }

        String category = dto.category();
        if (isBlank(category)) {
            throw new ValidationException("Event category cannot be empty");
        }
        try {
            EventCategory.valueOf(category.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new ValidationException("Invalid event category");
        }

        long duration = dto.duration();
        if (duration <= 0) {
            throw new ValidationException("Event duration must be positive");
        }
        if (duration > Integer.MAX_VALUE) {
            throw new ValidationException("Event duration is too large");
        }

        String organizationName = dto.OrganizationName();
        if (isBlank(organizationName)) {
            throw new ValidationException("Organization name cannot be empty");
        }
        if (organizationName.length() > 100) {
            throw new ValidationException("Organization name is too long");
        }
    }

    public void validateEventImage(MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new ValidationException("Event image is required");
        }

        String contentType = image.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType)) {
            throw new ValidationException("Unsupported image format. Use JPG or PNG");
        }

        if (image.getSize() > MAX_IMAGE_SIZE_BYTES) {
            throw new ValidationException("Image is too large. Maximum size is 5 MB");
        }
    }

    public void validatePerformanceCreation(PerformanceCreationDto dto) {
        if (dto == null) {
            throw new ValidationException("Performance cannot be null");
        }

        if (dto.eventId() <= 0) {
            throw new ValidationException("Event id must be positive");
        }

        String title = dto.titel();
        if (isBlank(title)) {
            throw new ValidationException("Performance title cannot be empty");
        }
        if (title.length() > 150) {
            throw new ValidationException("Performance title is too long");
        }

        LocalDate date = dto.date();
        LocalTime time = dto.time();
        if (date == null) {
            throw new ValidationException("Performance date cannot be null");
        }
        if (time == null) {
            throw new ValidationException("Performance time cannot be null");
        }
        LocalDateTime dateTime = LocalDateTime.of(date, time);
        if (!dateTime.isAfter(LocalDateTime.now())) {
            throw new ValidationException("Performance date and time must be in the future");
        }

        String city = dto.city();
        if (isBlank(city)) {
            throw new ValidationException("City cannot be empty");
        }
        if (city.length() > 100) {
            throw new ValidationException("City is too long");
        }

        String venue = dto.venue();
        if (isBlank(venue)) {
            throw new ValidationException("Venue cannot be empty");
        }
        if (venue.length() > 150) {
            throw new ValidationException("Venue is too long");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
