package com.aegispay.core.ledger.dto;

import com.aegispay.core.ledger.LedgerAccountType;
import com.aegispay.core.ledger.LedgerEntryType;

import java.time.Instant;
import java.util.UUID;

public record LedgerEntryResponse(
        UUID id,
        UUID transactionGroupId,
        UUID paymentId,
        LedgerAccountType accountType,
        LedgerEntryType entryType,
        Long amount,
        String currency,
        String description,
        Instant createdAt
) {}