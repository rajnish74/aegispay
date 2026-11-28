package com.aegispay.core.order;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {
    Optional<Order> findByIdAndMerchantId(UUID id, UUID merchantId);
    Page<Order> findByMerchantId(UUID merchantId, Pageable pageable);
}