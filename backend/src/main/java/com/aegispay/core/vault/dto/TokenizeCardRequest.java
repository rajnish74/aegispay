package com.aegispay.core.vault.dto;

import jakarta.validation.constraints.*;

public record TokenizeCardRequest(
        @NotBlank(message = "Card number is required")
        @Pattern(regexp = "^[0-9]{13,19}$", message = "Card number must be 13 to 19 digits")
        String cardNumber,

        @NotNull(message = "Expiry month is required")
        @Min(value = 1, message = "Expiry month must be between 1 and 12")
        @Max(value = 12, message = "Expiry month must be between 1 and 12")
        Integer expiryMonth,

        @NotNull(message = "Expiry year is required")
        @Min(value = 2025, message = "Card is expired")
        Integer expiryYear,

        @NotBlank(message = "CVV is required")
        @Pattern(regexp = "^[0-9]{3,4}$", message = "CVV must be 3 or 4 digits")
        String cvv,

        @NotBlank(message = "Cardholder name is required")
        @Size(min = 2, max = 100, message = "Cardholder name must be between 2 and 100 characters")
        String cardholderName
) {}