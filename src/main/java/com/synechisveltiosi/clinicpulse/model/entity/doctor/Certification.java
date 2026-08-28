package com.synechisveltiosi.clinicpulse.model.entity.doctor;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "doctor_certifications")
@Getter
@Setter
@ToString(exclude = "doctor")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Certification implements Serializable {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.AUTO)
    private UUID uuid;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_uuid", nullable = false)
    private Doctor doctor;

    @Column(nullable = false)
    private String certificationName;

    @Column(nullable = false)
    private String issuingOrganization;

    @Column(nullable = false)
    private LocalDate issueDate;

    private LocalDate expirationDate;

    private String certificateNumber;
}
