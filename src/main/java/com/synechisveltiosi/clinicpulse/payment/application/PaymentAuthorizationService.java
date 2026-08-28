package com.synechisveltiosi.clinicpulse.payment.application;

import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity.PaymentEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class PaymentAuthorizationService {
    public void requireRead(PaymentEntity p, Authentication a) {
        if (isAdmin(a) || has(a, "ROLE_SUPPORT_READ_ONLY")) return;
        UUID principal = parse(a.getName());
        if (has(a, "ROLE_PATIENT") && p.getPatientId().equals(principal)) return;
        if ((has(a, "ROLE_CLINIC_STAFF") || has(a, "ROLE_DOCTOR")) && p.getClinicId().toString().equals(a.getDetails()))
            return;
        throw new AccessDeniedException("Payment access denied");
    }

    public void requireRefund(PaymentEntity p, Authentication a) {
        if (isAdmin(a)) return;
        if (has(a, "ROLE_CLINIC_STAFF") && p.getClinicId().toString().equals(a.getDetails())) return;
        throw new AccessDeniedException("Refund access denied");
    }

    private boolean isAdmin(Authentication a) {
        return has(a, "ROLE_ADMIN");
    }

    private boolean has(Authentication a, String role) {
        return a.getAuthorities().stream().anyMatch(x -> x.getAuthority().equals(role));
    }

    private UUID parse(String v) {
        try {
            return UUID.fromString(v);
        } catch (Exception e) {
            throw new AccessDeniedException("JWT subject must be a UUID");
        }
    }
}
