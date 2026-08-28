package com.synechisveltiosi.clinicpulse.model.entity.patient;

import com.synechisveltiosi.clinicpulse.model.entity.account.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "patients")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Patient implements Serializable {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.AUTO)
    private UUID uuid;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_uuid", nullable = false, unique = true)
    @ToString.Exclude
    private User user;

    @Column(nullable = false, unique = true, length = 50)
    private String medicalRecordNumber;

    @Column(nullable = false)
    private LocalDate dateOfBirth;

    @Column(nullable = false, length = 30)
    private String gender;

    @Column(length = 10)
    private String bloodGroup;

    @Column(nullable = false, length = 30)
    private String phoneNumber;

    @Column(length = 254)
    private String email;

    @Column(length = 500)
    private String address;

    @Column(length = 150)
    private String emergencyContact;

    @Column(length = 4000)
    private String medicalHistory;

    @Column(length = 2000)
    private String allergies;
}
