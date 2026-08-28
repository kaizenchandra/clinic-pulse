package com.synechisveltiosi.clinicpulse.payment.application.port.out;

import java.util.UUID;

public interface IntegrationEventPublisher {
    void publish(UUID eventId, String eventType, String payload, String correlationId);
}
