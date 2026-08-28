package com.synechisveltiosi.clinicpulse.payment.adapter.out.gateway;

import com.synechisveltiosi.clinicpulse.payment.application.port.out.IntegrationEventPublisher;
import lombok.extern.slf4j.Slf4j;

import java.util.UUID;

@Slf4j
public final class LoggingIntegrationEventPublisher implements IntegrationEventPublisher {
    public void publish(UUID id, String type, String payload, String correlationId) {
        log.info("Published integration event id={} type={} correlationId={}", id, type, correlationId);
    }
}
