package com.synechisveltiosi.clinicpulse.payment.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.synechisveltiosi.clinicpulse.api.payment.PaymentApi.CreateAttemptRequest;
import com.synechisveltiosi.clinicpulse.api.payment.PaymentApi.CreatePaymentRequest;
import com.synechisveltiosi.clinicpulse.api.payment.PaymentApi.PaymentResponse;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.gateway.GatewayException;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity.IdempotencyRecordEntity;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity.PaymentAttemptEntity;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.entity.PaymentEntity;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.repository.IdempotencyJpaRepository;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.repository.PaymentAttemptJpaRepository;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.persistence.repository.PaymentJpaRepository;
import com.synechisveltiosi.clinicpulse.payment.application.port.out.AppointmentPort;
import com.synechisveltiosi.clinicpulse.payment.application.port.out.PaymentGateway;
import com.synechisveltiosi.clinicpulse.payment.application.port.out.PricingPort;
import com.synechisveltiosi.clinicpulse.payment.domain.model.*;
import com.synechisveltiosi.clinicpulse.payment.infrastructure.config.PaymentProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentApplicationService {
    private static final List<PaymentStatus> ACTIVE = List.of(PaymentStatus.CREATED, PaymentStatus.PAYMENT_PENDING, PaymentStatus.PAID, PaymentStatus.PARTIALLY_REFUNDED, PaymentStatus.REVIEW_REQUIRED);
    private final PaymentJpaRepository payments;
    private final PaymentAttemptJpaRepository attempts;
    private final IdempotencyJpaRepository idempotencies;
    private final AppointmentPort appointmentPort;
    private final PricingPort pricingPort;
    private final PaymentGateway gateway;
    private final PaymentProperties config;
    private final RequestHashingService hashing;
    private final PaymentQueryService queries;
    private final PaymentAuthorizationService authorization;
    private final TransactionTemplate tx;
    private final ObjectMapper mapper;

    public PaymentResponse create(UUID appointmentId, CreatePaymentRequest request, String key, String correlation, Authentication auth) {
        validateKey(key);
        validateReturnUrl(request.returnUrl());
        String scope = auth.getName();
        String hash = hashing.hash(request);
        PaymentResponse replay = replay(scope, "CREATE_PAYMENT", key, hash);
        if (replay != null) return replay;
        Set<String> roles = new HashSet<>();
        auth.getAuthorities().forEach(a -> roles.add(a.getAuthority()));
        var facts = appointmentPort.getPayableAppointment(appointmentId, scope, roles);
        if (!facts.payable()) throw PaymentException.conflict("APPOINTMENT_NOT_PAYABLE", "Appointment is not payable");
        if (!facts.allowedTimings().contains(request.paymentTiming()))
            throw PaymentException.conflict("PAYMENT_TIMING_NOT_ALLOWED", "Payment timing is not allowed");
        var price = pricingPort.priceFor(appointmentId);
        if (!price.total().currency().equals(config.currency()))
            throw PaymentException.conflict("UNSUPPORTED_CURRENCY", "Configured currency does not match trusted price");
        if (request.paymentTiming() == PaymentTiming.PAY_NOW)
            appointmentPort.reserveSlot(appointmentId, Instant.now().plus(config.reservationDuration()), correlation);
        Creation creation = tx.execute(s -> {
            claim(scope, "CREATE_PAYMENT", key, hash);
            if (payments.existsByAppointmentIdAndPricingVersionAndStatusIn(appointmentId, price.pricingVersion(), ACTIVE))
                throw PaymentException.conflict("DUPLICATE_PAYMENT", "An active payment already exists for this appointment price");
            Instant now = Instant.now();
            PaymentEntity p = payments.save(PaymentEntity.builder().id(UUID.randomUUID()).paymentReference("PAY-" + UUID.randomUUID().toString().replace("-", "").substring(0, 24).toUpperCase()).appointmentId(appointmentId).patientId(facts.patientId()).doctorId(facts.doctorId()).clinicId(facts.clinicId()).paymentTiming(request.paymentTiming()).status(request.paymentTiming() == PaymentTiming.PAY_NOW ? PaymentStatus.PAYMENT_PENDING : PaymentStatus.CREATED).amountMinor(price.total().minor()).currency(price.total().currency()).amountPaidMinor(0).amountRefundedMinor(0).pricingVersion(price.pricingVersion()).feeBreakdownSnapshot(price.feeBreakdownSnapshot()).dueAt(facts.paymentDueAt()).createdAt(now).updatedAt(now).build());
            PaymentAttemptEntity a = request.paymentTiming() == PaymentTiming.PAY_NOW ? newAttempt(p, request.upiMode(), now) : null;
            if (a != null) attempts.save(a);
            return new Creation(p, a);
        });
        PaymentResponse response = creation.attempt() == null ? queries.response(creation.payment(), null, null, null) : submit(creation.payment(), creation.attempt(), request.returnUrl(), correlation);
        completeIdempotency(scope, "CREATE_PAYMENT", key, response, 201);
        return response;
    }

    public PaymentResponse createAttempt(UUID paymentId, CreateAttemptRequest request, String key, String correlation, Authentication auth) {
        validateKey(key);
        validateReturnUrl(request.returnUrl());
        PaymentEntity p = queries.find(paymentId);
        authorization.requireRead(p, auth);
        String op = "CREATE_ATTEMPT:" + paymentId;
        String hash = hashing.hash(request);
        PaymentResponse replay = replay(auth.getName(), op, key, hash);
        if (replay != null) return replay;
        PaymentAttemptEntity a = tx.execute(s -> {
            PaymentEntity locked = payments.lockById(paymentId).orElseThrow(() -> PaymentException.notFound("Payment not found"));
            if (locked.getStatus() == PaymentStatus.PAID || locked.getStatus() == PaymentStatus.REFUNDED)
                throw PaymentException.conflict("PAYMENT_ALREADY_COMPLETED", "Payment is already completed");
            if (attempts.existsByPaymentIdAndStatusIn(paymentId, List.of(AttemptStatus.CREATED, AttemptStatus.SUBMISSION_UNKNOWN, AttemptStatus.PENDING, AttemptStatus.AUTHORIZED)))
                throw PaymentException.conflict("ACTIVE_ATTEMPT_EXISTS", "An attempt may still succeed; reconcile it first");
            claim(auth.getName(), op, key, hash);
            PaymentAttemptEntity created = newAttempt(locked, request.upiMode(), Instant.now());
            attempts.save(created);
            locked.setStatus(PaymentStatus.PAYMENT_PENDING);
            locked.setUpdatedAt(Instant.now());
            return created;
        });
        PaymentResponse response = submit(p, a, request.returnUrl(), correlation);
        completeIdempotency(auth.getName(), op, key, response, 201);
        return response;
    }

    public PaymentResponse cancelAttempt(UUID paymentId, UUID attemptId, String key, String correlation, Authentication auth) {
        PaymentEntity p = queries.find(paymentId);
        authorization.requireRead(p, auth);
        PaymentAttemptEntity a = attempts.findById(attemptId).filter(x -> x.getPaymentId().equals(paymentId)).orElseThrow(() -> PaymentException.notFound("Attempt not found"));
        if (!a.getStatus().mayStillSucceed()) return queries.response(p, a, null, null);
        var result = gateway.cancelPayment(a.getProviderOrderId(), a.getProviderIdempotencyKey() + ":cancel");
        tx.executeWithoutResult(s -> {
            AttemptStatePolicy.requireTransition(a.getStatus(), result.status());
            a.setStatus(result.status());
            a.setUpdatedAt(Instant.now());
            attempts.save(a);
        });
        return queries.response(p, a, null, null);
    }

    private PaymentResponse submit(PaymentEntity p, PaymentAttemptEntity a, java.net.URI returnUrl, String correlation) {
        PaymentGateway.AttemptResult result;
        try {
            result = gateway.createPaymentAttempt(new PaymentGateway.CreateAttemptCommand(p.getPaymentReference(), a.getId(), a.getProviderIdempotencyKey(), new Money(p.getAmountMinor(), p.getCurrency()), a.getExpiresAt(), a.getUpiMode(), returnUrl, correlation));
        } catch (GatewayException e) {
            tx.executeWithoutResult(s -> {
                a.setStatus(e.isAmbiguous() ? AttemptStatus.SUBMISSION_UNKNOWN : AttemptStatus.FAILED);
                a.setSanitizedFailureReason(e.isAmbiguous() ? "Provider submission outcome is unknown" : "Provider rejected the request");
                a.setUpdatedAt(Instant.now());
                attempts.save(a);
            });
            if (e.isAmbiguous())
                throw new PaymentException("AMBIGUOUS_PROVIDER_SUBMISSION", "Payment submission outcome is unknown; reconciliation is required", HttpStatus.ACCEPTED);
            throw new PaymentException("PROVIDER_REJECTION", "Provider rejected payment creation", HttpStatus.BAD_GATEWAY);
        }
        tx.executeWithoutResult(s -> {
            AttemptStatePolicy.requireTransition(a.getStatus(), result.status());
            a.setStatus(result.status());
            a.setProviderOrderId(result.providerOrderId());
            a.setProviderPaymentId(result.providerPaymentId());
            a.setProviderStatus(result.providerStatus());
            a.setProviderCorrelationId(result.correlationId());
            a.setInitiatedAt(Instant.now());
            a.setUpdatedAt(Instant.now());
            attempts.save(a);
        });
        return queries.response(p, a, result.actionUrl(), result.qrPayload());
    }

    private PaymentAttemptEntity newAttempt(PaymentEntity p, UpiMode mode, Instant now) {
        int number = attempts.findFirstByPaymentIdOrderByAttemptNumberDesc(p.getId()).map(x -> x.getAttemptNumber() + 1).orElse(1);
        UUID id = UUID.randomUUID();
        return PaymentAttemptEntity.builder().id(id).paymentId(p.getId()).attemptNumber(number).provider(gateway.provider()).paymentMethod(PaymentMethod.UPI).upiMode(mode).status(AttemptStatus.CREATED).providerIdempotencyKey(p.getPaymentReference() + "-A" + number).expiresAt(now.plus(config.attemptTtl())).createdAt(now).updatedAt(now).build();
    }

    private void claim(String principal, String operation, String key, String hash) {
        try {
            idempotencies.saveAndFlush(IdempotencyRecordEntity.builder().id(UUID.randomUUID()).principalScope(principal).operationName(operation).idempotencyKey(key).requestHash(hash).processingStatus(IdempotencyRecordEntity.ProcessingStatus.PROCESSING).createdAt(Instant.now()).expiresAt(Instant.now().plus(Duration.ofDays(180))).build());
        } catch (DataIntegrityViolationException e) {
            throw PaymentException.conflict("IDEMPOTENCY_REQUEST_IN_PROGRESS", "The idempotent request is already being processed");
        }
    }

    private PaymentResponse replay(String principal, String operation, String key, String hash) {
        return idempotencies.findByPrincipalScopeAndOperationNameAndIdempotencyKey(principal, operation, key).map(r -> {
            if (!r.getRequestHash().equals(hash))
                throw PaymentException.conflict("IDEMPOTENCY_KEY_REUSED", "Idempotency key was reused with a different request");
            if (r.getProcessingStatus() != IdempotencyRecordEntity.ProcessingStatus.COMPLETED)
                throw PaymentException.conflict("IDEMPOTENCY_REQUEST_IN_PROGRESS", "The idempotent request is still processing");
            try {
                return mapper.readValue(r.getResponseBody(), PaymentResponse.class);
            } catch (Exception e) {
                throw new IllegalStateException("Stored idempotency response is unreadable", e);
            }
        }).orElse(null);
    }

    private void completeIdempotency(String principal, String operation, String key, PaymentResponse response, int status) {
        tx.executeWithoutResult(s -> {
            var r = idempotencies.findByPrincipalScopeAndOperationNameAndIdempotencyKey(principal, operation, key).orElseThrow();
            r.setResourceId(response.id());
            r.setHttpStatus(status);
            r.setProcessingStatus(IdempotencyRecordEntity.ProcessingStatus.COMPLETED);
            try {
                r.setResponseBody(mapper.writeValueAsString(response));
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
            idempotencies.save(r);
        });
    }

    private void validateKey(String key) {
        if (key == null || key.isBlank() || key.length() > 120)
            throw new IllegalArgumentException("A valid Idempotency-Key header is required");
    }

    private void validateReturnUrl(java.net.URI url) {
        if (url == null) return;
        String origin = url.getScheme() + "://" + url.getAuthority();
        if (!"https".equalsIgnoreCase(url.getScheme()) || !config.allowedReturnOrigins().contains(origin))
            throw new IllegalArgumentException("returnUrl origin is not approved");
    }

    private record Creation(PaymentEntity payment, PaymentAttemptEntity attempt) {
    }
}
