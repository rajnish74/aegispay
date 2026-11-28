package com.aegispay.core.payment;

import com.aegispay.core.auth.User;
import com.aegispay.core.payment.dto.InitiatePaymentRequest;
import com.aegispay.core.payment.dto.PaymentResponse;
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
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Idempotent payment initiation and tracking")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @Operation(
            summary = "Initiate a payment for an order",
            description = "Requires an Idempotency-Key header. Retrying with the same key safely returns the original payment without double-charging."
    )
    public ResponseEntity<PaymentResponse> initiatePayment(
            @AuthenticationPrincipal User user,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody InitiatePaymentRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentService.initiatePayment(user.getId(), idempotencyKey, request));
    }

    @GetMapping("/{paymentId}")
    @Operation(
            summary = "Get payment by ID",
            description = "Fetches a single payment belonging to the authenticated merchant."
    )
    public ResponseEntity<PaymentResponse> getPayment(
            @AuthenticationPrincipal User user,
            @PathVariable UUID paymentId
    ) {
        return ResponseEntity.ok(paymentService.getPayment(user.getId(), paymentId));
    }

    @GetMapping
    @Operation(
            summary = "List merchant payments",
            description = "Returns a paginated list of payments for the authenticated merchant, sorted newest first."
    )
    public ResponseEntity<Page<PaymentResponse>> listPayments(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(paymentService.listPayments(user.getId(), page, size));
    }
}