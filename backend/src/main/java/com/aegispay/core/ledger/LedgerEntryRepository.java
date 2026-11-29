package com.aegispay.core.ledger;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, UUID> {

    Page<LedgerEntry> findByMerchantId(UUID merchantId, Pageable pageable);

    @Query("""
            SELECT COALESCE(SUM(CASE WHEN l.entryType = 'CREDIT' THEN l.amount ELSE -l.amount END), 0)
            FROM LedgerEntry l
            WHERE l.merchant.id = :merchantId AND l.accountType = :accountType
            """)
    Long calculateBalance(@Param("merchantId") UUID merchantId, @Param("accountType") LedgerAccountType accountType);
}