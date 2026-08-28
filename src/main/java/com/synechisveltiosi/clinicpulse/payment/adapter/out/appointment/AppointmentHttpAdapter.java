package com.synechisveltiosi.clinicpulse.payment.adapter.out.appointment;

import com.synechisveltiosi.clinicpulse.payment.application.port.out.AppointmentPort;
import com.synechisveltiosi.clinicpulse.payment.application.port.out.PricingPort;
import com.synechisveltiosi.clinicpulse.payment.domain.model.Money;
import com.synechisveltiosi.clinicpulse.payment.domain.model.PaymentTiming;
import com.synechisveltiosi.clinicpulse.payment.infrastructure.config.PaymentProperties;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Component
public class AppointmentHttpAdapter implements AppointmentPort, PricingPort {
    private final RestClient client;

    public AppointmentHttpAdapter(PaymentProperties p) {
        client = RestClient.builder().baseUrl(p.appointment().baseUrl().toString()).defaultHeader("Authorization", "Bearer " + p.appointment().serviceToken()).build();
    }

    public AppointmentFacts getPayableAppointment(UUID id, String principal, Set<String> authorities) {
        FactsResponse r = client.get().uri("/internal/v1/appointments/{id}/payment-facts", id).header("X-Principal-Id", principal).retrieve().body(FactsResponse.class);
        if (r == null) throw new IllegalStateException("Empty appointment response");
        return new AppointmentFacts(id, r.patientId(), r.doctorId(), r.clinicId(), r.payable(), r.allowedTimings(), r.paymentDueAt());
    }

    public void reserveSlot(UUID id, Instant until, String correlation) {
        client.post().uri("/internal/v1/appointments/{id}/reservations", id).header("X-Correlation-Id", correlation).body(Map.of("reservedUntil", until)).retrieve().toBodilessEntity();
    }

    public TrustedPrice priceFor(UUID id) {
        PriceResponse r = client.get().uri("/internal/v1/appointments/{id}/price", id).retrieve().body(PriceResponse.class);
        if (r == null) throw new IllegalStateException("Empty pricing response");
        return new TrustedPrice(new Money(r.amountMinor(), r.currency()), r.pricingVersion(), r.feeBreakdownSnapshot());
    }

    private record FactsResponse(UUID patientId, UUID doctorId, UUID clinicId, boolean payable,
                                 Set<PaymentTiming> allowedTimings, Instant paymentDueAt) {
    }

    private record PriceResponse(long amountMinor, String currency, String pricingVersion,
                                 String feeBreakdownSnapshot) {
    }
}
