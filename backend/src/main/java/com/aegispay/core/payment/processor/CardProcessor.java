package com.aegispay.core.payment.processor;

import com.aegispay.core.payment.Payment;
import com.aegispay.core.payment.PaymentMethod;
import com.aegispay.core.payment.dto.InitiatePaymentRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Component
public class CardProcessor implements PaymentProcessor {

    @Override
    public PaymentMethod supportedMethod() {
        return PaymentMethod.CARD;
    }

    @Override
    public PaymentProcessResult process(Payment payment, InitiatePaymentRequest request) {
        String last4 = request.details() != null ? request.details().get("cardLast4") : null;
        if (last4 == null || !last4.matches("^[0-9]{4}$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valid 4-digit cardLast4 is required");
        }

        if (request.simulateFailure()) {
            return PaymentProcessResult.failure("CARD_DECLINED: 3DS authentication failed or insufficient limit");
        }
        return PaymentProcessResult.success("card_auth_" + UUID.randomUUID().toString().substring(0, 12));
    }
}