package com.aegispay.core.refund;

import com.aegispay.core.auth.User;
import com.aegispay.core.refund.dto.CreateRefundRequest;
import com.aegispay.core.refund.dto.RefundResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/refunds")
@RequiredArgsConstructor
@Tag(name = "Refunds", description = "Idempotent full and partial refunds with double-entry ledger reversal")
public class RefundController {

    private final RefundService refundService;

    @PostMapping
    @Operation(
            summary = "Create a full or partial refund",
            description = "Requires an Idempotency-Key header. Omit 'amount' to refund the full remaining captured amount."
    )
    public ResponseEntity<RefundResponse> createRefund(
            @AuthenticationPrincipal User user,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody CreateRefundRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(refundService.createRefund(user.getId(), idempotencyKey, request));
    }

    @GetMapping("/{refundId}")
    @Operation(summary = "Get refund by ID")
    public ResponseEntity<RefundResponse> getRefund(
            @AuthenticationPrincipal User user,
            @PathVariable UUID refundId
    ) {
        return ResponseEntity.ok(refundService.getRefund(user.getId(), refundId));
    }

    @GetMapping
    @Operation(summary = "List merchant refunds")
    public ResponseEntity<Page<RefundResponse>> listRefunds(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(refundService.listRefunds(user.getId(), page, size));
    }
}
