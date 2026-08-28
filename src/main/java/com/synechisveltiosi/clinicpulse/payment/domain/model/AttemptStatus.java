package com.synechisveltiosi.clinicpulse.payment.domain.model;

public enum AttemptStatus {
    CREATED, SUBMISSION_UNKNOWN, PENDING, AUTHORIZED, SUCCEEDED, FAILED, EXPIRED, CANCELLED;

    public boolean mayStillSucceed() {
        return this == CREATED || this == SUBMISSION_UNKNOWN || this == PENDING || this == AUTHORIZED;
    }
}
