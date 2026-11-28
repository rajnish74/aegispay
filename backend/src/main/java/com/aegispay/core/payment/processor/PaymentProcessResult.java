package com.aegispay.core.payment.processor;

public record PaymentProcessResult(
        boolean success,
        String providerReference,
        String failureReason
) {
    public static PaymentProcessResult success(String providerReference) {
        return new PaymentProcessResult(true, providerReference, null);
    }

    public static PaymentProcessResult failure(String failureReason) {
        return new PaymentProcessResult(false, null, failureReason);
    }
}