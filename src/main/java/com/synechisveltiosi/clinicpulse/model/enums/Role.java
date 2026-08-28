package com.synechisveltiosi.clinicpulse.model.enums;

public enum Role {
    USER,
    ADMIN,
    DOCTOR,
    PATIENT;

    public static Role fromString(String role) {
        if (role == null || role.isBlank()) {
            return USER;
        }
        for (Role r : values()) {
            if (r.name().equalsIgnoreCase(role.trim())) {
                return r;
            }
        }
        return USER;
    }
}
