package com.aegispay.core.order.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateOrderRequest(
        @NotNull(message = "Amount is required (in lowest currency unit, e.g. paise)")
        @Min(value = 100, message = "Minimum order amount is 100 paise (INR 1.00)")
        Long amount,

        @Pattern(regexp = "^[A-Z]{3}$", message = "Currency must be a 3-letter ISO code (e.g. INR)")
        String currency,

        @NotBlank(message = "Receipt ID is required")
        @Size(max = 100, message = "Receipt must not exceed 100 characters")
        String receipt,

        @Size(max = 1000, message = "Notes must not exceed 1000 characters")
        String notes
) {}