package com.aegispay.core.payment.dto;

import com.aegispay.core.payment.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record InitiatePaymentRequest(
        @NotNull(message = "Order ID is required")
        UUID orderId,

        @NotNull(message = "Payment method is required")
        PaymentMethod method,

        @NotNull(message = "Payment details are required")
        @Valid
        PaymentDetails details,

        boolean simulateFailure
) {}