package com.aegispay.core.vault;

import com.aegispay.core.auth.User;
import com.aegispay.core.vault.dto.CardTokenResponse;
import com.aegispay.core.vault.dto.TokenizeCardRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tokens")
@RequiredArgsConstructor
@Tag(name = "Card Vault & Tokenization", description = "PCI-DSS scoped card tokenization using AES-256-GCM")
public class CardVaultController {

    private final CardVaultService cardVaultService;

    @PostMapping("/card")
    @Operation(
            summary = "Tokenize a payment card",
            description = "Validates card via Luhn check, encrypts PAN with AES-256-GCM, discards CVV, and returns a safe reusable token."
    )
    public ResponseEntity<CardTokenResponse> tokenizeCard(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody TokenizeCardRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cardVaultService.tokenize(user.getId(), request));
    }
}