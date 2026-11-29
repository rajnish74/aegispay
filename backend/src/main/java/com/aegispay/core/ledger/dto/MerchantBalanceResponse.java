package com.aegispay.core.ledger.dto;

import java.util.UUID;

public record MerchantBalanceResponse(
        UUID merchantId,
        Long availableBalance,
        Long totalPlatformFees,
        String currency
) {}