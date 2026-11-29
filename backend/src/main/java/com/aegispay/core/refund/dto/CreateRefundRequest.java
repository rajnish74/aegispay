package com.aegispay.core.refund.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateRefundRequest(
        @NotNull(message = "Payment ID is required")
        UUID paymentId,

        @Min(value = 100, message = "Minimum refund amount is 100 paise (INR 1.00)")
        Long amount, // Optional: null bhejoge toh remaining full amount refund ho jayega

        @Size(max = 255, message = "Reason must not exceed 255 characters")
        String reason
) {}