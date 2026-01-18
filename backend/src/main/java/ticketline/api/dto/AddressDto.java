package ticketline.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddressDto(
    @NotBlank
    @Size(max = 255)
    String line1,
    @Size(max = 255)
    String line2,
    @NotBlank
    @Size(max = 100)
    String city,
    @NotBlank
    @Size(max = 32)
    String postalCode,
    @NotBlank
    @Size(max = 64)
    String country
) {}
