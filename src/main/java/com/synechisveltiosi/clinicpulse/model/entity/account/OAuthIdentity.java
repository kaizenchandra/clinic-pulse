package com.synechisveltiosi.clinicpulse.model.entity.account;

import com.synechisveltiosi.clinicpulse.model.enums.OAuthProvider;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "oauth_identities",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_oauth_identity_provider_subject",
                columnNames = {"provider", "provider_subject"}
        ),
        indexes = @Index(name = "idx_oauth_identity_user", columnList = "user_uuid")
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OAuthIdentity {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.AUTO)
    private UUID uuid;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_uuid", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OAuthProvider provider;

    @Column(name = "provider_subject", nullable = false, length = 255)
    private String providerSubject;

    @Column(length = 254)
    private String emailAtProvider;

    @Column(nullable = false)
    private boolean emailVerified;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant lastLoginAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = createdAt == null ? now : createdAt;
        lastLoginAt = lastLoginAt == null ? now : lastLoginAt;
    }
}
