package com.aegispay.core.payment.processor;

import com.aegispay.core.payment.Payment;
import com.aegispay.core.payment.PaymentMethod;
import com.aegispay.core.payment.dto.InitiatePaymentRequest;
import com.aegispay.core.payment.dto.PaymentDetails;
import com.aegispay.core.vault.CardToken;
import com.aegispay.core.vault.CardTokenRepository;
import com.aegispay.core.vault.CardValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CardProcessor implements PaymentProcessor {

    private final CardTokenRepository cardTokenRepository;

    @Override
    public PaymentMethod supportedMethod() {
        return PaymentMethod.CARD;
    }

    @Override
    public PaymentProcessResult process(Payment payment, InitiatePaymentRequest request) {
        if (!(request.details() instanceof PaymentDetails.CardDetails cardDetails)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CARD payment requires CARD details");
        }

        CardToken token = cardTokenRepository
                .findByTokenAndMerchantId(cardDetails.cardToken(), payment.getMerchant().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or unknown card token"));

        if (CardValidator.isExpired(token.getExpiryMonth(), token.getExpiryYear())) {
            return PaymentProcessResult.failure("CARD_EXPIRED: Tokenized card has expired");
        }

        if (request.simulateFailure()) {
            return PaymentProcessResult.failure("CARD_DECLINED: 3DS authentication failed or insufficient limit");
        }

        return PaymentProcessResult.success(
                "card_" + token.getCardNetwork().name().toLowerCase() + "_" + UUID.randomUUID().toString().substring(0, 10)
        );
    }
}