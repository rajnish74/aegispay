package com.aegispay.core.merchant;

import com.aegispay.core.auth.User;
import com.aegispay.core.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "merchants")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Merchant extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "business_name", nullable = false, length = 200)
    private String businessName;

    @Enumerated(EnumType.STRING)
    @Column(name = "business_type", nullable = false, length = 50)
    private BusinessType businessType;

    @Column(name = "pan_number", length = 20)
    private String panNumber;

    @Column(length = 20)
    private String gstin;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "kyc_status", nullable = false, length = 30)
    private KycStatus kycStatus = KycStatus.PENDING;

    @Builder.Default
    @Column(name = "is_live_mode", nullable = false)
    private boolean isLiveMode = false;

    @Column(name = "api_key_public", nullable = false, unique = true, length = 100)
    private String apiKeyPublic;

    @Column(name = "api_key_secret_hash", nullable = false, length = 64)
    private String apiKeySecretHash;

    @Column(name = "webhook_url", length = 500)
    private String webhookUrl;

    @Column(name = "webhook_secret", length = 100)
    private String webhookSecret;
}