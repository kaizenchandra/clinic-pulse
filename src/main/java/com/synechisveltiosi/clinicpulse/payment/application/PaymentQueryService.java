package com.synechisveltiosi.clinicpulse.payment.application;

import com.synechisveltiosi.clinicpulse.api.payment.PaymentApi.*;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity.PaymentAttemptEntity;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity.PaymentEntity;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.repository.PaymentAttemptJpaRepository;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.repository.PaymentJpaRepository;
import com.synechisveltiosi.clinicpulse.payment.domain.model.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentQueryService {
    private final PaymentJpaRepository payments;
    private final PaymentAttemptJpaRepository attempts;
    private final PaymentAuthorizationService authorization;

    public PaymentResponse get(UUID id, Authentication auth) {
        PaymentEntity p = find(id);
        authorization.requireRead(p, auth);
        return response(p, attempts.findFirstByPaymentIdOrderByAttemptNumberDesc(id).orElse(null), null, null);
    }

    public PaymentPage list(UUID appointmentId, int page, int size, Authentication auth) {
        if (size < 1 || size > 100) throw new IllegalArgumentException("size must be between 1 and 100");
        Page<PaymentEntity> result = payments.findByAppointmentId(appointmentId, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by("id"))));
        result.forEach(p -> authorization.requireRead(p, auth));
        return new PaymentPage(result.stream().map(this::summary).toList(), page, size, result.getTotalElements());
    }

    public PaymentEntity find(UUID id) {
        return payments.findById(id).orElseThrow(() -> PaymentException.notFound("Payment not found"));
    }

    public PaymentResponse response(PaymentEntity p, PaymentAttemptEntity a, java.net.URI action, String qr) {
        return new PaymentResponse(p.getId(), p.getPaymentReference(), p.getAppointmentId(), money(p.getAmountMinor(), p.getCurrency()), money(p.getAmountPaidMinor(), p.getCurrency()), money(p.getAmountRefundedMinor(), p.getCurrency()), p.getPaymentTiming(), p.getStatus(), a == null ? null : new AttemptResponse(a.getId(), a.getAttemptNumber(), a.getStatus(), a.getUpiMode(), action, qr, a.getExpiresAt()), p.getDueAt(), p.getPaidAt(), p.getCreatedAt(), "/api/v1/payments/" + p.getId());
    }

    private PaymentSummary summary(PaymentEntity p) {
        return new PaymentSummary(p.getId(), p.getPaymentReference(), p.getAppointmentId(), money(p.getAmountMinor(), p.getCurrency()), p.getPaymentTiming(), p.getStatus(), p.getCreatedAt());
    }

    private MoneyDto money(long minor, String currency) {
        Money m = new Money(minor, currency);
        return new MoneyDto(m.major(), currency);
    }
}
