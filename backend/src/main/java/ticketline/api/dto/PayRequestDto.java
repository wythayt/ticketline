package ticketline.api.dto;

import jakarta.validation.constraints.Email;

public record PayRequestDto(
    @Email
    String receiptEmail,
    AddressDto address
) {
    public record AddressDto(
        String fullName,
        String phone,
        String line1,
        String line2,
        String city,
        String state,
        String postalCode,
        String country
    ) {}
}
