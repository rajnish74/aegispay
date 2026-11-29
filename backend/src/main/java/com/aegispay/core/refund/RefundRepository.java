package com.aegispay.core.refund;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface RefundRepository extends JpaRepository<Refund, UUID> {

    Optional<Refund> findByMerchantIdAndIdempotencyKey(UUID merchantId, String idempotencyKey);

    Optional<Refund> findByIdAndMerchantId(UUID id, UUID merchantId);

    Page<Refund> findByMerchantId(UUID merchantId, Pageable pageable);

    @Query("""
            SELECT COALESCE(SUM(r.amount), 0)
            FROM Refund r
            WHERE r.payment.id = :paymentId AND r.status = 'PROCESSED'
            """)
    Long sumProcessedRefundsByPaymentId(@Param("paymentId") UUID paymentId);
}