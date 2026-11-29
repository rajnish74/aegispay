package com.aegispay.core.refund.dto;

import com.aegispay.core.refund.RefundStatus;

import java.time.Instant;
import java.util.UUID;

public record RefundResponse(
        UUID id,
        UUID paymentId,
        UUID merchantId,
        Long amount,
        String currency,
        RefundStatus status,
        String reason,
        String idempotencyKey,
        String providerReference,
        Instant createdAt,
        Instant updatedAt
) {}