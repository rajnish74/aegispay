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
public class NetbankingProcessor implements PaymentProcessor {

    @Override
    public PaymentMethod supportedMethod() {
        return PaymentMethod.NETBANKING;
    }

    @Override
    public PaymentProcessResult process(Payment payment, InitiatePaymentRequest request) {
        if (!(request.details() instanceof PaymentDetails.NetbankingDetails nb)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "NETBANKING payment requires NETBANKING details");
        }

        if (request.simulateFailure()) {
            return PaymentProcessResult.failure("NB_DECLINED: Bank gateway session expired");
        }
        return PaymentProcessResult.success("nb_" + nb.bankCode().trim().toLowerCase() + "_" + UUID.randomUUID().toString().substring(0, 10));
    }
}