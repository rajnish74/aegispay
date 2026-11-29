package com.aegispay.core.payment;

import com.aegispay.core.ledger.LedgerService;
import com.aegispay.core.merchant.Merchant;
import com.aegispay.core.merchant.MerchantRepository;
import com.aegispay.core.order.Order;
import com.aegispay.core.order.OrderRepository;
import com.aegispay.core.order.OrderStatus;
import com.aegispay.core.payment.dto.InitiatePaymentRequest;
import com.aegispay.core.payment.dto.PaymentResponse;
import com.aegispay.core.payment.processor.PaymentProcessResult;
import com.aegispay.core.payment.processor.PaymentProcessor;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final MerchantRepository merchantRepository;
    private final PaymentMapper paymentMapper;
    private final List<PaymentProcessor> paymentProcessors;
    private final LedgerService ledgerService;

    @Transactional
    public PaymentResponse initiatePayment(UUID userId, String idempotencyKey, InitiatePaymentRequest request) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Idempotency-Key header is required");
        }

        Merchant merchant = getMerchantOrThrow(userId);
        String cleanKey = idempotencyKey.trim();

        // 1. Idempotency check: return existing payment on retry
        Optional<Payment> existing = paymentRepository.findByMerchantIdAndIdempotencyKey(merchant.getId(), cleanKey);
        if (existing.isPresent()) {
            return paymentMapper.toResponse(existing.get());
        }

        Order order = orderRepository.findByIdAndMerchantIdForUpdate(request.orderId(), merchant.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        if (order.getStatus() == OrderStatus.PAID) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order is already paid");
        }
        if (order.getStatus() == OrderStatus.EXPIRED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order is no longer payable");
        }

        // 3. Create payment in INITIATED state
        Payment payment = Payment.builder()
                .order(order)
                .merchant(merchant)
                .amount(order.getAmount())
                .currency(order.getCurrency())
                .method(request.method())
                .status(PaymentStatus.INITIATED)
                .idempotencyKey(cleanKey)
                .build();

        // 4. Route to the right PaymentProcessor (Strategy Pattern)
        PaymentProcessor processor = paymentProcessors.stream()
                .filter(p -> p.supportedMethod() == request.method())
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported payment method"));

        PaymentProcessResult result = processor.process(payment, request);

        if (result.success()) {
            payment.setStatus(PaymentStatus.CAPTURED);
            payment.setProviderReference(result.providerReference());
            order.setStatus(OrderStatus.PAID);
        } else {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason(result.failureReason());
            order.setStatus(OrderStatus.ATTEMPTED);
        }

        orderRepository.save(order);
        Payment saved = paymentRepository.save(payment);

        if (saved.getStatus() == PaymentStatus.CAPTURED) {
            ledgerService.recordPaymentCapture(saved);
        }

        return paymentMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPayment(UUID userId, UUID paymentId) {
        Merchant merchant = getMerchantOrThrow(userId);
        Payment payment = paymentRepository.findByIdAndMerchantId(paymentId, merchant.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));
        return paymentMapper.toResponse(payment);
    }

    @Transactional(readOnly = true)
    public Page<PaymentResponse> listPayments(UUID userId, int page, int size) {
        Merchant merchant = getMerchantOrThrow(userId);
        int safeSize = Math.min(Math.max(size, 1), 100);
        var pageable = PageRequest.of(Math.max(page, 0), safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        return paymentRepository.findByMerchantId(merchant.getId(), pageable)
                .map(paymentMapper::toResponse);
    }

    private Merchant getMerchantOrThrow(UUID userId) {
        return merchantRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Merchant onboarding required before processing payments"
                ));
    }
}