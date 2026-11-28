package com.aegispay.core.payment.dto;

import com.aegispay.core.payment.PaymentMethod;
import com.aegispay.core.payment.PaymentStatus;

import java.time.Instant;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        UUID orderId,
        UUID merchantId,
        Long amount,
        String currency,
        PaymentMethod method,
        PaymentStatus status,
        String idempotencyKey,
        String providerReference,
        String failureReason,
        Instant createdAt,
        Instant updatedAt
) {}