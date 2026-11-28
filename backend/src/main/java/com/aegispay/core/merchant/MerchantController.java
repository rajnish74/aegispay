package com.aegispay.core.merchant;

import com.aegispay.core.auth.User;
import com.aegispay.core.merchant.dto.MerchantOnboardRequest;
import com.aegispay.core.merchant.dto.MerchantResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/merchants")
@RequiredArgsConstructor
@Tag(name = "Merchant Onboarding & Keys", description = "Merchant business profile, KYC status, and API key management")
public class MerchantController {

    private final MerchantService merchantService;

    @PostMapping("/onboard")
    @Operation(
            summary = "Onboard current user as a merchant",
            description = "Creates a merchant profile in PENDING KYC status and generates test API keys. Secret key is returned only once."
    )
    public ResponseEntity<MerchantResponse> onboard(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody MerchantOnboardRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(merchantService.onboard(user, request));
    }

    @GetMapping("/me")
    @Operation(
            summary = "Get current merchant profile",
            description = "Fetches business profile, KYC status, and public API key for the authenticated merchant."
    )
    public ResponseEntity<MerchantResponse> getMyProfile(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(merchantService.getMyMerchantProfile(user.getId()));
    }

    @PostMapping("/me/rotate-keys")
    @Operation(
            summary = "Rotate merchant API keys",
            description = "Generates a new public/secret key pair and invalidates the previous secret key hash."
    )
    public ResponseEntity<MerchantResponse> rotateKeys(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(merchantService.rotateKeys(user.getId()));
    }
}