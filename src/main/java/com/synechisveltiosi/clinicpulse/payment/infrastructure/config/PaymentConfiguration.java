package com.synechisveltiosi.clinicpulse.payment.infrastructure.config;

import com.synechisveltiosi.clinicpulse.payment.adapter.out.gateway.LoggingIntegrationEventPublisher;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.gateway.ProviderHttpPaymentGateway;
import com.synechisveltiosi.clinicpulse.payment.adapter.out.gateway.SandboxPaymentGateway;
import com.synechisveltiosi.clinicpulse.payment.application.port.out.IntegrationEventPublisher;
import com.synechisveltiosi.clinicpulse.payment.application.port.out.PaymentGateway;
import net.javacrumbs.shedlock.core.LockProvider;
import net.javacrumbs.shedlock.provider.jdbctemplate.JdbcTemplateLockProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
@EnableAsync
@EnableConfigurationProperties(PaymentProperties.class)
public class PaymentConfiguration {
    @Bean
    PaymentGateway paymentGateway(PaymentProperties p) {
        return "sandbox".equalsIgnoreCase(p.gateway().mode()) ? new SandboxPaymentGateway(p) : new ProviderHttpPaymentGateway(p);
    }

    @Bean
    IntegrationEventPublisher integrationEventPublisher() {
        return new LoggingIntegrationEventPublisher();
    }

    @Bean
    LockProvider lockProvider(JdbcTemplate jdbcTemplate) {
        return new JdbcTemplateLockProvider(jdbcTemplate);
    }
}
