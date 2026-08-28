package com.synechisveltiosi.clinicpulse.payment.domain.model;

import java.util.Map;
import java.util.Set;

public final class AttemptStatePolicy {
    private static final Map<AttemptStatus, Set<AttemptStatus>> ALLOWED = Map.of(
            AttemptStatus.CREATED, Set.of(AttemptStatus.PENDING, AttemptStatus.SUBMISSION_UNKNOWN, AttemptStatus.FAILED),
            AttemptStatus.SUBMISSION_UNKNOWN, Set.of(AttemptStatus.PENDING, AttemptStatus.AUTHORIZED, AttemptStatus.SUCCEEDED,
                    AttemptStatus.FAILED, AttemptStatus.EXPIRED),
            AttemptStatus.PENDING, Set.of(AttemptStatus.AUTHORIZED, AttemptStatus.SUCCEEDED, AttemptStatus.FAILED,
                    AttemptStatus.EXPIRED, AttemptStatus.CANCELLED),
            AttemptStatus.AUTHORIZED, Set.of(AttemptStatus.SUCCEEDED, AttemptStatus.FAILED, AttemptStatus.CANCELLED),
            AttemptStatus.SUCCEEDED, Set.of(), AttemptStatus.FAILED, Set.of(),
            AttemptStatus.EXPIRED, Set.of(), AttemptStatus.CANCELLED, Set.of()
    );

    private AttemptStatePolicy() {
    }

    public static void requireTransition(AttemptStatus from, AttemptStatus to) {
        if (from != to && !ALLOWED.getOrDefault(from, Set.of()).contains(to))
            throw new IllegalStateException("Invalid attempt transition from " + from + " to " + to);
    }
}
