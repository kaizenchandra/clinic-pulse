package com.synechisveltiosi.clinicpulse.payment.infrastructure.scheduling;

import com.synechisveltiosi.clinicpulse.payment.application.OutboxPublisher;
import com.synechisveltiosi.clinicpulse.payment.application.PaymentExpiryService;
import com.synechisveltiosi.clinicpulse.payment.application.PaymentReconciliationService;
import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PaymentSchedulers {
    private final PaymentExpiryService expiry;
    private final PaymentReconciliationService reconciliation;
    private final OutboxPublisher outbox;

    @Scheduled(fixedDelayString = "${payment.schedules.expiry-delay:PT30S}")
    @SchedulerLock(name = "paymentExpiry", lockAtMostFor = "PT25S")
    public void expire() {
        expiry.expireBatch(UUID.randomUUID().toString());
    }

    @Scheduled(fixedDelayString = "${payment.schedules.reconciliation-delay:PT1M}")
    @SchedulerLock(name = "paymentReconciliation", lockAtMostFor = "PT50S")
    public void reconcile() {
        reconciliation.reconcileBatch(UUID.randomUUID().toString());
    }

    @Scheduled(fixedDelayString = "${payment.schedules.outbox-delay:PT2S}")
    @SchedulerLock(name = "paymentOutbox", lockAtMostFor = "PT10S")
    public void outbox() {
        outbox.publishBatch();
    }
}
