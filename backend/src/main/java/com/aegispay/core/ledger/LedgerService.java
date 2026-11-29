package com.aegispay.core.ledger;

import com.aegispay.core.common.exception.AegisPayException;
import com.aegispay.core.ledger.dto.LedgerEntryResponse;
import com.aegispay.core.ledger.dto.MerchantBalanceResponse;
import com.aegispay.core.merchant.Merchant;
import com.aegispay.core.merchant.MerchantRepository;
import com.aegispay.core.payment.Payment;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LedgerService {

    private static final long PLATFORM_FEE_BPS = 200L; // 2.00% platform fee

    private final LedgerEntryRepository ledgerEntryRepository;
    private final MerchantRepository merchantRepository;

    @Transactional
    public void recordPaymentCapture(Payment payment) {
        long grossAmount = payment.getAmount();
        long platformFee = (grossAmount * PLATFORM_FEE_BPS) / 10_000L;
        long merchantNet = grossAmount - platformFee;

        UUID txGroupId = UUID.randomUUID();
        String currency = payment.getCurrency();
        Merchant merchant = payment.getMerchant();

        LedgerEntry gatewayDebit = LedgerEntry.builder()
                .transactionGroupId(txGroupId)
                .merchant(merchant)
                .payment(payment)
                .accountType(LedgerAccountType.GATEWAY_RECEIVABLE)
                .entryType(LedgerEntryType.DEBIT)
                .amount(grossAmount)
                .currency(currency)
                .description("Payment captured: " + payment.getProviderReference())
                .build();

        LedgerEntry merchantCredit = LedgerEntry.builder()
                .transactionGroupId(txGroupId)
                .merchant(merchant)
                .payment(payment)
                .accountType(LedgerAccountType.MERCHANT_PAYABLE)
                .entryType(LedgerEntryType.CREDIT)
                .amount(merchantNet)
                .currency(currency)
                .description("Merchant net payout credit (98%)")
                .build();

        LedgerEntry feeCredit = LedgerEntry.builder()
                .transactionGroupId(txGroupId)
                .merchant(merchant)
                .payment(payment)
                .accountType(LedgerAccountType.PLATFORM_FEE)
                .entryType(LedgerEntryType.CREDIT)
                .amount(platformFee)
                .currency(currency)
                .description("AegisPay platform fee (2%)")
                .build();

        ledgerEntryRepository.saveAll(List.of(gatewayDebit, merchantCredit, feeCredit));
    }

    @Transactional
    public void recordRefund(com.aegispay.core.refund.Refund refund) {
        UUID txGroupId = UUID.randomUUID();
        long refundAmount = refund.getAmount();

        LedgerEntry merchantDebit = LedgerEntry.builder()
                .transactionGroupId(txGroupId)
                .merchant(refund.getMerchant())
                .payment(refund.getPayment())
                .accountType(LedgerAccountType.MERCHANT_PAYABLE)
                .entryType(LedgerEntryType.DEBIT)
                .amount(refundAmount)
                .currency(refund.getCurrency())
                .description("Refund debited from merchant payable: " + refund.getProviderReference())
                .build();

        LedgerEntry gatewayCredit = LedgerEntry.builder()
                .transactionGroupId(txGroupId)
                .merchant(refund.getMerchant())
                .payment(refund.getPayment())
                .accountType(LedgerAccountType.GATEWAY_RECEIVABLE)
                .entryType(LedgerEntryType.CREDIT)
                .amount(refundAmount)
                .currency(refund.getCurrency())
                .description("Refund credited back to customer via gateway: " + refund.getProviderReference())
                .build();

        ledgerEntryRepository.saveAll(List.of(merchantDebit, gatewayCredit));
    }

    @Transactional(readOnly = true)
    public MerchantBalanceResponse getMerchantBalance(UUID userId) {
        Merchant merchant = getMerchantOrThrow(userId);
        Long payableBalance = ledgerEntryRepository.calculateBalance(merchant.getId(), LedgerAccountType.MERCHANT_PAYABLE);
        Long platformFees = ledgerEntryRepository.calculateBalance(merchant.getId(), LedgerAccountType.PLATFORM_FEE);

        return new MerchantBalanceResponse(
                merchant.getId(),
                payableBalance,
                platformFees,
                "INR"
        );
    }

    @Transactional(readOnly = true)
    public Page<LedgerEntryResponse> listEntries(UUID userId, int page, int size) {
        Merchant merchant = getMerchantOrThrow(userId);
        int safeSize = Math.min(Math.max(size, 1), 100);
        var pageable = PageRequest.of(Math.max(page, 0), safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));

        return ledgerEntryRepository.findByMerchantId(merchant.getId(), pageable)
                .map(entry -> new LedgerEntryResponse(
                        entry.getId(),
                        entry.getTransactionGroupId(),
                        entry.getPayment() != null ? entry.getPayment().getId() : null,
                        entry.getAccountType(),
                        entry.getEntryType(),
                        entry.getAmount(),
                        entry.getCurrency(),
                        entry.getDescription(),
                        entry.getCreatedAt()
                ));
    }

    private Merchant getMerchantOrThrow(UUID userId) {
        return merchantRepository.findByUserId(userId)
                .orElseThrow(() -> new AegisPayException(
                        HttpStatus.FORBIDDEN,
                        "MERCHANT_NOT_ONBOARDED",
                        "Merchant onboarding required to access ledger"
                ));
    }
}