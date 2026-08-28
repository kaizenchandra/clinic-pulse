package com.synechisveltiosi.clinicpulse.model.entity.doctor;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "doctor_educations")
@Getter
@Setter
@ToString(exclude = "doctor")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Education implements Serializable {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.AUTO)
    private UUID uuid;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_uuid", nullable = false)
    private Doctor doctor;

    @Column(nullable = false)
    private String degree;

    @Column(nullable = false)
    private String institution;

    private String fieldOfStudy;

    private LocalDate startDate;

    private LocalDate endDate;

    private Integer graduationYear;
}
