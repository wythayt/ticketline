package ticketline.api.dto;

import jakarta.validation.constraints.Email;

public record PayRequestDto(
    @Email
    String receiptEmail
) {}
