package com.aegispay.core.payment.processor;

import com.aegispay.core.payment.Payment;
import com.aegispay.core.payment.PaymentMethod;
import com.aegispay.core.payment.dto.InitiatePaymentRequest;

public interface PaymentProcessor {
    PaymentMethod supportedMethod();
    PaymentProcessResult process(Payment payment, InitiatePaymentRequest request);
}