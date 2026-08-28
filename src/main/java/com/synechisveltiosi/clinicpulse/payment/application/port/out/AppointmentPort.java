package com.synechisveltiosi.clinicpulse.payment.application.port.out;

import com.synechisveltiosi.clinicpulse.payment.domain.model.PaymentTiming;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public interface AppointmentPort {
    AppointmentFacts getPayableAppointment(UUID appointmentId, String principalId, Set<String> authorities);

    void reserveSlot(UUID appointmentId, Instant until, String correlationId);

    record AppointmentFacts(UUID appointmentId, UUID patientId, UUID doctorId, UUID clinicId, boolean payable,
                            Set<PaymentTiming> allowedTimings, Instant paymentDueAt) {
    }
}
