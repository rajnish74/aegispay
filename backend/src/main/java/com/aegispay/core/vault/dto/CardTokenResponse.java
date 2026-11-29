package com.aegispay.core.vault.dto;

import com.aegispay.core.vault.CardNetwork;

import java.time.Instant;

public record CardTokenResponse(
        String token,
        String cardLast4,
        CardNetwork cardNetwork,
        Integer expiryMonth,
        Integer expiryYear,
        String cardholderName,
        Instant createdAt
) {}