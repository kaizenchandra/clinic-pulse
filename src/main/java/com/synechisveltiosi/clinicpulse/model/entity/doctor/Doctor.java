package com.synechisveltiosi.clinicpulse.model.entity.doctor;

import com.synechisveltiosi.clinicpulse.model.entity.account.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "doctors", indexes = {
        @Index(name = "idx_doctors_postal_code", columnList = "postal_code"),
        @Index(name = "idx_doctors_coordinates", columnList = "latitude,longitude")
})
@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Doctor implements Serializable {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.AUTO)
    private UUID uuid;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_uuid", unique = true)
    @ToString.Exclude
    private User user;

    @Column(nullable = false)
    private String specialization;

    @Column(nullable = false, unique = true)
    private String licenseNumber;

    private Integer yearsOfExperience;

    @Column(length = 2000)
    private String bio;

    @Embedded
    private ContactDetails contactDetails;

    @OneToMany(mappedBy = "doctor", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    private List<Certification> certifications = new ArrayList<>();

    @OneToMany(mappedBy = "doctor", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    private List<Education> educations = new ArrayList<>();

    @OneToMany(mappedBy = "doctor", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    private List<InsuranceDetails> insuranceDetails = new ArrayList<>();

    public void addCertification(Certification certification) {
        if (certifications == null) {
            certifications = new ArrayList<>();
        }
        certifications.add(certification);
        certification.setDoctor(this);
    }

    public void removeCertification(Certification certification) {
        if (certifications != null) {
            certifications.remove(certification);
            certification.setDoctor(null);
        }
    }

    public void clearCertifications() {
        if (certifications != null) {
            for (Certification certification : certifications) {
                certification.setDoctor(null);
            }
            certifications.clear();
        }
    }

    public void addEducation(Education education) {
        if (educations == null) {
            educations = new ArrayList<>();
        }
        educations.add(education);
        education.setDoctor(this);
    }

    public void removeEducation(Education education) {
        if (educations != null) {
            educations.remove(education);
            education.setDoctor(null);
        }
    }

    public void clearEducations() {
        if (educations != null) {
            for (Education education : educations) {
                education.setDoctor(null);
            }
            educations.clear();
        }
    }

    public void addInsuranceDetails(InsuranceDetails insurance) {
        if (insuranceDetails == null) {
            insuranceDetails = new ArrayList<>();
        }
        insuranceDetails.add(insurance);
        insurance.setDoctor(this);
    }

    public void removeInsuranceDetails(InsuranceDetails insurance) {
        if (insuranceDetails != null) {
            insuranceDetails.remove(insurance);
            insurance.setDoctor(null);
        }
    }

    public void clearInsuranceDetails() {
        if (insuranceDetails != null) {
            for (InsuranceDetails insurance : insuranceDetails) {
                insurance.setDoctor(null);
            }
            insuranceDetails.clear();
        }
    }
}
