package com.aegispay.core.payment.processor;

import com.aegispay.core.payment.Payment;
import com.aegispay.core.payment.PaymentMethod;
import com.aegispay.core.payment.dto.InitiatePaymentRequest;
import com.aegispay.core.payment.dto.PaymentDetails;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Component
public class UpiProcessor implements PaymentProcessor {

    @Override
    public PaymentMethod supportedMethod() {
        return PaymentMethod.UPI;
    }

    @Override
    public PaymentProcessResult process(Payment payment, InitiatePaymentRequest request) {
        if (!(request.details() instanceof PaymentDetails.UpiDetails)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "UPI payment requires UPI details");
        }

        if (request.simulateFailure()) {
            return PaymentProcessResult.failure("UPI_DECLINED: Collect request timed out or rejected by user");
        }
        return PaymentProcessResult.success("upi_npci_" + UUID.randomUUID().toString().substring(0, 12));
    }
}