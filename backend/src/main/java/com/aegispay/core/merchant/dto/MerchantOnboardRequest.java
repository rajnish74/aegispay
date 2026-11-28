package com.aegispay.core.merchant.dto;

import com.aegispay.core.merchant.BusinessType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MerchantOnboardRequest(
        @NotBlank(message = "Business name is required")
        @Size(min = 2, max = 200, message = "Business name must be between 2 and 200 characters")
        String businessName,

        @NotNull(message = "Business type is required")
        BusinessType businessType,

        @Pattern(regexp = "^([A-Z]{5}[0-9]{4}[A-Z])?$", message = "Invalid PAN format (e.g. ABCDE1234F)")
        String panNumber,

        @Pattern(regexp = "^([0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z])?$", message = "Invalid GSTIN format")
        String gstin
) {}