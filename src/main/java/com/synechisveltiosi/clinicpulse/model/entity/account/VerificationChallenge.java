package com.synechisveltiosi.clinicpulse.model.entity.account;

import com.synechisveltiosi.clinicpulse.model.enums.VerificationType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "verification_challenges", indexes =
        @Index(name = "idx_verification_active", columnList = "user_uuid,type,consumed_at,created_at"))
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class VerificationChallenge {
    @Id @UuidGenerator
    private UUID uuid;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_uuid", nullable = false)
    private User user;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10)
    private VerificationType type;
    @Column(nullable = false, length = 254)
    private String destination;
    @Column(name = "code_hash", nullable = false, length = 64)
    private String codeHash;
    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "consumed_at")
    private Instant consumedAt;
    @Builder.Default @Column(nullable = false)
    private int attempts = 0;
}
