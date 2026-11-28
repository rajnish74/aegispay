package com.aegispay.core.merchant.dto;

import com.aegispay.core.merchant.BusinessType;
import com.aegispay.core.merchant.KycStatus;

import java.time.Instant;
import java.util.UUID;

public record MerchantResponse(
        UUID id,
        String businessName,
        BusinessType businessType,
        String panNumber,
        String gstin,
        KycStatus kycStatus,
        boolean liveMode,
        String apiKeyPublic,
        String secretKeyOnce,
        Instant createdAt
) {}