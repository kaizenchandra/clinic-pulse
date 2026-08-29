package com.synechisveltiosi.clinicpulse.repository;

import com.synechisveltiosi.clinicpulse.model.entity.account.VerificationChallenge;
import com.synechisveltiosi.clinicpulse.model.enums.VerificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface VerificationChallengeRepository extends JpaRepository<VerificationChallenge, UUID> {
    Optional<VerificationChallenge> findFirstByUserUuidAndTypeAndConsumedAtIsNullOrderByCreatedAtDesc(
            UUID userUuid, VerificationType type);
}
