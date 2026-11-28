package com.aegispay.core.merchant;

import com.aegispay.core.auth.User;
import com.aegispay.core.merchant.dto.MerchantOnboardRequest;
import com.aegispay.core.merchant.dto.MerchantResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MerchantService {

    private final MerchantRepository merchantRepository;
    private final ApiKeyGenerator apiKeyGenerator;

    @Transactional
    public MerchantResponse onboard(User user, MerchantOnboardRequest request) {
        if (merchantRepository.existsByUserId(user.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Merchant profile already exists for this user");
        }

        boolean liveMode = false;
        String publicKey = apiKeyGenerator.generatePublicKey(liveMode);
        String rawSecretKey = apiKeyGenerator.generateSecretKey(liveMode);
        String secretHash = apiKeyGenerator.sha256Hex(rawSecretKey);

        Merchant merchant = Merchant.builder()
                .user(user)
                .businessName(request.businessName().trim())
                .businessType(request.businessType())
                .panNumber(normalizeUpper(request.panNumber()))
                .gstin(normalizeUpper(request.gstin()))
                .kycStatus(KycStatus.PENDING)
                .isLiveMode(liveMode)
                .apiKeyPublic(publicKey)
                .apiKeySecretHash(secretHash)
                .build();

        Merchant saved = merchantRepository.save(merchant);
        return toResponse(saved, rawSecretKey);
    }

    @Transactional(readOnly = true)
    public MerchantResponse getMyMerchantProfile(UUID userId) {
        Merchant merchant = merchantRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Merchant profile not found"));

        return toResponse(merchant, null);
    }

    @Transactional
    public MerchantResponse rotateKeys(UUID userId) {
        Merchant merchant = merchantRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Merchant profile not found"));

        String newPublicKey = apiKeyGenerator.generatePublicKey(merchant.isLiveMode());
        String newRawSecretKey = apiKeyGenerator.generateSecretKey(merchant.isLiveMode());
        String newSecretHash = apiKeyGenerator.sha256Hex(newRawSecretKey);

        merchant.setApiKeyPublic(newPublicKey);
        merchant.setApiKeySecretHash(newSecretHash);

        Merchant updated = merchantRepository.save(merchant);
        return toResponse(updated, newRawSecretKey);
    }

    private String normalizeUpper(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim().toUpperCase();
    }

    private MerchantResponse toResponse(Merchant m, String secretKeyOnce) {
        return new MerchantResponse(
                m.getId(),
                m.getBusinessName(),
                m.getBusinessType(),
                m.getPanNumber(),
                m.getGstin(),
                m.getKycStatus(),
                m.isLiveMode(),
                m.getApiKeyPublic(),
                secretKeyOnce,
                m.getCreatedAt()
        );
    }
}