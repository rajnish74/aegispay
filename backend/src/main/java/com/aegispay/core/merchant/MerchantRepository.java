package com.aegispay.core.merchant;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface MerchantRepository extends JpaRepository<Merchant, UUID> {
    Optional<Merchant> findByUserId(UUID userId);
    boolean existsByUserId(UUID userId);
    Optional<Merchant> findByApiKeySecretHash(String apiKeySecretHash);

    @Query("SELECT m FROM Merchant m JOIN FETCH m.user WHERE m.apiKeySecretHash = :hash")
    Optional<Merchant> findByApiKeySecretHashWithUser(@Param("hash") String hash);
}