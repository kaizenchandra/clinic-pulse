CREATE TABLE payments
(
    id                UUID PRIMARY KEY,
    payment_reference VARCHAR(40) NOT NULL UNIQUE,
    appointment_id    UUID        NOT NULL,
    patient_id        UUID        NOT NULL,
    doctor_id         UUID        NOT NULL,
    clinic_id         UUID        NOT NULL,
    payment_timing    VARCHAR(24) NOT NULL,
    status            VARCHAR(24) NOT NULL,
    amount_minor      BIGINT      NOT NULL CHECK (amount_minor > 0),
    currency          CHAR(3)     NOT NULL CHECK (currency ~ '^[A-Z]{3}$'
) ,
 amount_paid_minor BIGINT NOT NULL DEFAULT 0 CHECK (amount_paid_minor >= 0),
 amount_refunded_minor BIGINT NOT NULL DEFAULT 0 CHECK (amount_refunded_minor >= 0),
 pricing_version VARCHAR(80) NOT NULL, fee_breakdown_snapshot TEXT NOT NULL,
 due_at TIMESTAMPTZ, paid_at TIMESTAMPTZ, created_at TIMESTAMPTZ NOT NULL, updated_at TIMESTAMPTZ NOT NULL,
 version BIGINT NOT NULL DEFAULT 0,
 CHECK (amount_paid_minor <= amount_minor), CHECK (amount_refunded_minor <= amount_paid_minor)
);
CREATE UNIQUE INDEX uq_active_appointment_price ON payments (appointment_id, pricing_version) WHERE status IN ('CREATED','PAYMENT_PENDING','PAID','PARTIALLY_REFUNDED','REVIEW_REQUIRED');
CREATE INDEX idx_payment_patient_created ON payments (patient_id, created_at DESC);
CREATE INDEX idx_payment_clinic_created ON payments (clinic_id, created_at DESC);

CREATE TABLE payment_attempts
(
    id                       UUID PRIMARY KEY,
    payment_id               UUID         NOT NULL REFERENCES payments (id),
    attempt_number           INTEGER      NOT NULL CHECK (attempt_number > 0),
    provider                 VARCHAR(40)  NOT NULL,
    payment_method           VARCHAR(12)  NOT NULL,
    upi_mode                 VARCHAR(12)  NOT NULL,
    status                   VARCHAR(24)  NOT NULL,
    provider_order_id        VARCHAR(255),
    provider_payment_id      VARCHAR(255),
    provider_idempotency_key VARCHAR(100) NOT NULL,
    provider_status          VARCHAR(100),
    provider_error_code      VARCHAR(100),
    sanitized_failure_reason VARCHAR(500),
    provider_correlation_id  VARCHAR(255),
    expires_at               TIMESTAMPTZ,
    initiated_at             TIMESTAMPTZ,
    completed_at             TIMESTAMPTZ,
    created_at               TIMESTAMPTZ  NOT NULL,
    updated_at               TIMESTAMPTZ  NOT NULL,
    version                  BIGINT       NOT NULL DEFAULT 0,
    UNIQUE (payment_id, attempt_number),
    UNIQUE (provider, provider_idempotency_key)
);
CREATE UNIQUE INDEX uq_attempt_provider_order ON payment_attempts (provider, provider_order_id) WHERE provider_order_id IS NOT NULL;
CREATE UNIQUE INDEX uq_attempt_provider_payment ON payment_attempts (provider, provider_payment_id) WHERE provider_payment_id IS NOT NULL;
CREATE INDEX idx_attempt_reconcile ON payment_attempts (status, updated_at);
CREATE INDEX idx_attempt_expiry ON payment_attempts (status, expires_at);

CREATE TABLE refunds
(
    id               UUID PRIMARY KEY,
    payment_id       UUID        NOT NULL REFERENCES payments (id),
    refund_reference VARCHAR(48) NOT NULL UNIQUE,
    amount_minor     BIGINT      NOT NULL CHECK (amount_minor > 0),
    currency         CHAR(3)     NOT NULL CHECK (currency ~ '^[A-Z]{3}$'
) , reason VARCHAR(200) NOT NULL,
 status VARCHAR(24) NOT NULL, provider_idempotency_key VARCHAR(100) NOT NULL UNIQUE, provider_refund_id VARCHAR(255) UNIQUE,
 provider_status VARCHAR(100), sanitized_failure_reason VARCHAR(500), completed_at TIMESTAMPTZ,
 created_at TIMESTAMPTZ NOT NULL, updated_at TIMESTAMPTZ NOT NULL, version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_refund_payment_status ON refunds (payment_id, status);

CREATE TABLE provider_webhook_events
(
    id                UUID PRIMARY KEY,
    provider          VARCHAR(40)  NOT NULL,
    event_id          VARCHAR(150) NOT NULL,
    payload_hash      CHAR(64)     NOT NULL,
    encrypted_payload TEXT,
    processing_status VARCHAR(16)  NOT NULL,
    retry_count       INTEGER      NOT NULL DEFAULT 0 CHECK (retry_count >= 0),
    sanitized_failure VARCHAR(500),
    received_at       TIMESTAMPTZ  NOT NULL,
    processed_at      TIMESTAMPTZ,
    UNIQUE (provider, event_id)
);
CREATE INDEX idx_webhook_processing ON provider_webhook_events (processing_status, received_at);

CREATE TABLE idempotency_records
(
    id                UUID PRIMARY KEY,
    principal_scope   VARCHAR(100) NOT NULL,
    operation_name    VARCHAR(80)  NOT NULL,
    idempotency_key   VARCHAR(120) NOT NULL,
    request_hash      CHAR(64)     NOT NULL,
    resource_id       UUID,
    http_status       INTEGER,
    response_body     TEXT,
    processing_status VARCHAR(16)  NOT NULL,
    created_at        TIMESTAMPTZ  NOT NULL,
    expires_at        TIMESTAMPTZ  NOT NULL,
    UNIQUE (principal_scope, operation_name, idempotency_key)
);
CREATE INDEX idx_idempotency_expiry ON idempotency_records (expires_at);

CREATE TABLE outbox_events
(
    id              UUID PRIMARY KEY,
    event_type      VARCHAR(80)  NOT NULL,
    event_version   INTEGER      NOT NULL CHECK (event_version > 0),
    aggregate_id    UUID         NOT NULL,
    appointment_id  UUID,
    payload         TEXT         NOT NULL,
    correlation_id  VARCHAR(100) NOT NULL,
    causation_id    VARCHAR(255),
    status          VARCHAR(16)  NOT NULL,
    attempts        INTEGER      NOT NULL DEFAULT 0 CHECK (attempts >= 0),
    occurred_at     TIMESTAMPTZ  NOT NULL,
    published_at    TIMESTAMPTZ,
    next_attempt_at TIMESTAMPTZ,
    last_error      VARCHAR(500)
);
CREATE INDEX idx_outbox_claim ON outbox_events (status, next_attempt_at, occurred_at);

CREATE TABLE reconciliation_records
(
    id             UUID PRIMARY KEY,
    aggregate_id   UUID         NOT NULL,
    aggregate_type VARCHAR(20)  NOT NULL,
    outcome        VARCHAR(30)  NOT NULL,
    detail         VARCHAR(500),
    reconciled_at  TIMESTAMPTZ  NOT NULL,
    correlation_id VARCHAR(100) NOT NULL
);
CREATE INDEX idx_reconciliation_aggregate ON reconciliation_records (aggregate_id, reconciled_at DESC);

CREATE TABLE payment_audit_events
(
    id             UUID PRIMARY KEY,
    payment_id     UUID         NOT NULL REFERENCES payments (id),
    event_type     VARCHAR(60)  NOT NULL,
    actor          VARCHAR(100) NOT NULL,
    details        TEXT         NOT NULL,
    occurred_at    TIMESTAMPTZ  NOT NULL,
    correlation_id VARCHAR(100) NOT NULL
);
CREATE INDEX idx_payment_audit ON payment_audit_events (payment_id, occurred_at);

CREATE TABLE shedlock
(
    name       VARCHAR(64) PRIMARY KEY,
    lock_until TIMESTAMPTZ  NOT NULL,
    locked_at  TIMESTAMPTZ  NOT NULL,
    locked_by  VARCHAR(255) NOT NULL
);
