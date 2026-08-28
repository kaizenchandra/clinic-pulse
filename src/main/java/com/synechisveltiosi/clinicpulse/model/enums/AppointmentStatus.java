package com.synechisveltiosi.clinicpulse.model.enums;

import java.util.EnumSet;
import java.util.Set;

public enum AppointmentStatus {
    SCHEDULED,
    CONFIRMED,
    COMPLETED,
    CANCELLED,
    NO_SHOW;

    public boolean blocksTimeSlot() {
        return this == SCHEDULED || this == CONFIRMED;
    }

    public boolean canTransitionTo(AppointmentStatus target) {
        if (this == target) {
            return true;
        }
        return allowedTransitions().contains(target);
    }

    private Set<AppointmentStatus> allowedTransitions() {
        return switch (this) {
            case SCHEDULED -> EnumSet.of(CONFIRMED, CANCELLED);
            case CONFIRMED -> EnumSet.of(COMPLETED, CANCELLED, NO_SHOW);
            case COMPLETED, CANCELLED, NO_SHOW -> EnumSet.noneOf(AppointmentStatus.class);
        };
    }
}
