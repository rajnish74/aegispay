package com.aegispay.core.ledger;

import com.aegispay.core.auth.User;
import com.aegispay.core.ledger.dto.LedgerEntryResponse;
import com.aegispay.core.ledger.dto.MerchantBalanceResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ledger")
@RequiredArgsConstructor
@Tag(name = "Ledger & Balance", description = "Immutable double-entry accounting ledger and merchant balance")
public class LedgerController {

    private final LedgerService ledgerService;

    @GetMapping("/balance")
    @Operation(
            summary = "Get merchant balance",
            description = "Dynamically computes available payable balance and total platform fees from immutable ledger entries."
    )
    public ResponseEntity<MerchantBalanceResponse> getBalance(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ledgerService.getMerchantBalance(user.getId()));
    }

    @GetMapping("/entries")
    @Operation(
            summary = "List ledger entries",
            description = "Returns a paginated list of immutable double-entry accounting records for the merchant."
    )
    public ResponseEntity<Page<LedgerEntryResponse>> listEntries(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ledgerService.listEntries(user.getId(), page, size));
    }
}