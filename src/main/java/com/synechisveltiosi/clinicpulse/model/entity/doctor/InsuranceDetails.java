package com.synechisveltiosi.clinicpulse.model.entity.doctor;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "doctor_insurance_details")
@Getter
@Setter
@ToString(exclude = "doctor")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InsuranceDetails implements Serializable {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.AUTO)
    private UUID uuid;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_uuid", nullable = false)
    private Doctor doctor;

    @Column(nullable = false)
    private String providerName;

    @Column(nullable = false)
    private String policyNumber;

    private String groupNumber;

    private String planType;

    private LocalDate expirationDate;
}
