package com.aegispay.core.order.dto;

import com.aegispay.core.order.OrderStatus;

import java.time.Instant;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        UUID merchantId,
        Long amount,
        String currency,
        String receipt,
        OrderStatus status,
        String notes,
        Instant createdAt,
        Instant updatedAt
) {}