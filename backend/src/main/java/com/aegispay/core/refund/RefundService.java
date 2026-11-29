package com.aegispay.core.refund;

import com.aegispay.core.common.exception.AegisPayException;
import com.aegispay.core.ledger.LedgerService;
import com.aegispay.core.merchant.Merchant;
import com.aegispay.core.merchant.MerchantRepository;
import com.aegispay.core.payment.Payment;
import com.aegispay.core.payment.PaymentRepository;
import com.aegispay.core.payment.PaymentStatus;
import com.aegispay.core.refund.dto.CreateRefundRequest;
import com.aegispay.core.refund.dto.RefundResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefundService {

    private final RefundRepository refundRepository;
    private final PaymentRepository paymentRepository;
    private final MerchantRepository merchantRepository;
    private final LedgerService ledgerService;
    private final RefundMapper refundMapper;

    @Transactional
    public RefundResponse createRefund(UUID userId, String idempotencyKey, CreateRefundRequest request) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new AegisPayException(HttpStatus.BAD_REQUEST, "MISSING_IDEMPOTENCY_KEY", "Idempotency-Key header is required");
        }

        Merchant merchant = getMerchantOrThrow(userId);
        String cleanKey = idempotencyKey.trim();

        // 1. Idempotency check
        Optional<Refund> existing = refundRepository.findByMerchantIdAndIdempotencyKey(merchant.getId(), cleanKey);
        if (existing.isPresent()) {
            return refundMapper.toResponse(existing.get());
        }

        // 2. Lock payment row to prevent concurrent over-refunds
        Payment payment = paymentRepository.findByIdAndMerchantIdForUpdate(request.paymentId(), merchant.getId())
                .orElseThrow(() -> new AegisPayException(HttpStatus.NOT_FOUND, "PAYMENT_NOT_FOUND", "Payment not found"));

        if (payment.getStatus() != PaymentStatus.CAPTURED && payment.getStatus() != PaymentStatus.PARTIALLY_REFUNDED) {
            throw new AegisPayException(
                    HttpStatus.CONFLICT,
                    "PAYMENT_NOT_REFUNDABLE",
                    "Only CAPTURED or PARTIALLY_REFUNDED payments can be refunded"
            );
        }

        long alreadyRefunded = refundRepository.sumProcessedRefundsByPaymentId(payment.getId());
        long remainingRefundable = payment.getAmount() - alreadyRefunded;

        long refundAmount = (request.amount() == null) ? remainingRefundable : request.amount();

        if (refundAmount <= 0 || refundAmount > remainingRefundable) {
            throw new AegisPayException(
                    HttpStatus.BAD_REQUEST,
                    "REFUND_AMOUNT_EXCEEDED",
                    "Refund amount exceeds remaining refundable balance (" + remainingRefundable + " paise)"
            );
        }

        // 3. Create and process refund
        Refund refund = Refund.builder()
                .payment(payment)
                .merchant(merchant)
                .amount(refundAmount)
                .currency(payment.getCurrency())
                .status(RefundStatus.PROCESSED)
                .reason(request.reason() != null ? request.reason().trim() : null)
                .idempotencyKey(cleanKey)
                .providerReference("rfnd_" + UUID.randomUUID().toString().substring(0, 12))
                .build();

        Refund saved = refundRepository.save(refund);

        // 4. Update payment status (PARTIALLY_REFUNDED vs REFUNDED)
        if (alreadyRefunded + refundAmount == payment.getAmount()) {
            payment.setStatus(PaymentStatus.REFUNDED);
        } else {
            payment.setStatus(PaymentStatus.PARTIALLY_REFUNDED);
        }
        paymentRepository.save(payment);

        // 5. Record double-entry ledger reversal atomically
        ledgerService.recordRefund(saved);

        return refundMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public RefundResponse getRefund(UUID userId, UUID refundId) {
        Merchant merchant = getMerchantOrThrow(userId);
        Refund refund = refundRepository.findByIdAndMerchantId(refundId, merchant.getId())
                .orElseThrow(() -> new AegisPayException(HttpStatus.NOT_FOUND, "REFUND_NOT_FOUND", "Refund not found"));
        return refundMapper.toResponse(refund);
    }

    @Transactional(readOnly = true)
    public Page<RefundResponse> listRefunds(UUID userId, int page, int size) {
        Merchant merchant = getMerchantOrThrow(userId);
        int safeSize = Math.min(Math.max(size, 1), 100);
        var pageable = PageRequest.of(Math.max(page, 0), safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        return refundRepository.findByMerchantId(merchant.getId(), pageable)
                .map(refundMapper::toResponse);
    }

    private Merchant getMerchantOrThrow(UUID userId) {
        return merchantRepository.findByUserId(userId)
                .orElseThrow(() -> new AegisPayException(
                        HttpStatus.FORBIDDEN,
                        "MERCHANT_NOT_ONBOARDED",
                        "Merchant onboarding required to manage refunds"
                ));
    }
}