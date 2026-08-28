package com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity;

import com.synechisveltiosi.clinicpulse.payment.domain.model.PaymentStatus;
import com.synechisveltiosi.clinicpulse.payment.domain.model.PaymentTiming;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payments")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentEntity {
    @Id
    private UUID id;
    @Column(nullable = false, unique = true, length = 40)
    private String paymentReference;
    @Column(nullable = false)
    private UUID appointmentId;
    @Column(nullable = false)
    private UUID patientId;
    @Column(nullable = false)
    private UUID doctorId;
    @Column(nullable = false)
    private UUID clinicId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private PaymentTiming paymentTiming;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private PaymentStatus status;
    @Column(nullable = false)
    private long amountMinor;
    @Column(nullable = false, length = 3)
    private String currency;
    @Column(nullable = false)
    private long amountPaidMinor;
    @Column(nullable = false)
    private long amountRefundedMinor;
    @Column(nullable = false, length = 80)
    private String pricingVersion;
    @Column(nullable = false, columnDefinition = "text")
    private String feeBreakdownSnapshot;
    private Instant dueAt;
    private Instant paidAt;
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @Column(nullable = false)
    private Instant updatedAt;
    @Version
    private long version;
}
