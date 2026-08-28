CREATE TABLE IF NOT EXISTS oauth_identities
(
    uuid
    UUID
    PRIMARY
    KEY,
    user_uuid
    UUID
    NOT
    NULL,
    provider
    VARCHAR
(
    20
) NOT NULL,
    provider_subject VARCHAR
(
    255
) NOT NULL,
    email_at_provider VARCHAR
(
    254
),
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL,
    last_login_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_oauth_identity_provider_subject UNIQUE
(
    provider,
    provider_subject
)
    );

CREATE INDEX IF NOT EXISTS idx_oauth_identity_user ON oauth_identities(user_uuid);
