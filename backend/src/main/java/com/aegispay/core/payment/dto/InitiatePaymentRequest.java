package com.aegispay.core.payment.dto;

import com.aegispay.core.payment.PaymentMethod;
import jakarta.validation.constraints.NotNull;

import java.util.Map;
import java.util.UUID;

public record InitiatePaymentRequest(
        @NotNull(message = "Order ID is required")
        UUID orderId,

        @NotNull(message = "Payment method is required")
        PaymentMethod method,

        Map<String, String> details,

        boolean simulateFailure
) {}