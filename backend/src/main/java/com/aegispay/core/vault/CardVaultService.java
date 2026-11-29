package com.aegispay.core.vault;

import com.aegispay.core.merchant.Merchant;
import com.aegispay.core.merchant.MerchantRepository;
import com.aegispay.core.vault.dto.CardTokenResponse;
import com.aegispay.core.vault.dto.TokenizeCardRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CardVaultService {

    private final CardTokenRepository cardTokenRepository;
    private final MerchantRepository merchantRepository;
    private final CardEncryptionService encryptionService;

    @Transactional
    public CardTokenResponse tokenize(UUID userId, TokenizeCardRequest request) {
        Merchant merchant = merchantRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Merchant onboarding required before tokenizing cards"
                ));

        String rawPan = request.cardNumber().trim();

        if (!CardValidator.isValidLuhn(rawPan)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid card number (failed Luhn check)");
        }
        if (CardValidator.isExpired(request.expiryMonth(), request.expiryYear())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Card is expired");
        }

        String tokenValue = "tok_card_" + UUID.randomUUID().toString().replace("-", "").substring(0, 20);
        String encryptedPan = encryptionService.encrypt(rawPan);
        String last4 = rawPan.substring(rawPan.length() - 4);
        CardNetwork network = CardValidator.detectNetwork(rawPan);

        CardToken cardToken = CardToken.builder()
                .merchant(merchant)
                .token(tokenValue)
                .encryptedPan(encryptedPan)
                .cardLast4(last4)
                .cardNetwork(network)
                .expiryMonth(request.expiryMonth())
                .expiryYear(request.expiryYear())
                .cardholderName(request.cardholderName().trim())
                .build();

        CardToken saved = cardTokenRepository.save(cardToken);

        return new CardTokenResponse(
                saved.getToken(),
                saved.getCardLast4(),
                saved.getCardNetwork(),
                saved.getExpiryMonth(),
                saved.getExpiryYear(),
                saved.getCardholderName(),
                saved.getCreatedAt()
        );
    }
}