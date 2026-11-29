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
public class WalletProcessor implements PaymentProcessor {

    @Override
    public PaymentMethod supportedMethod() {
        return PaymentMethod.WALLET;
    }

    @Override
    public PaymentProcessResult process(Payment payment, InitiatePaymentRequest request) {
        if (!(request.details() instanceof PaymentDetails.WalletDetails wallet)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "WALLET payment requires WALLET details");
        }

        if (request.simulateFailure()) {
            return PaymentProcessResult.failure("WALLET_DECLINED: Insufficient wallet balance");
        }
        return PaymentProcessResult.success("wal_" + wallet.walletProvider().trim().toLowerCase() + "_" + UUID.randomUUID().toString().substring(0, 10));
    }
}