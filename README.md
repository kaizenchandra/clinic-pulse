# Clinic Pulse

The payment bounded context collects appointment fees through UPI without trusting browser redirects or gateway-create
responses as settlement evidence. A payment reaches `PAID` only through a verified webhook or authoritative
reconciliation.

## Run locally

Requirements: Java 21, Maven, Docker and Docker Compose.

```bash
cp .env.example .env
docker compose up -d
mvn clean verify
mvn spring-boot:run
```

Mailpit captures development email over SMTP at `localhost:1025`. Open its inbox at
<http://localhost:8025>. It requires no username, password, or TLS. Override `MAIL_PORT` or `MAIL_UI_PORT` in `.env`
if either host port is already in use.

The sandbox gateway returns `PENDING`. Sign sandbox callbacks with HMAC-SHA256 over `<unix-timestamp>.<exact-body>`
using `PAYMENT_WEBHOOK_SECRETS`, and send the hex digest in `X-Webhook-Signature`. The timestamp goes in
`X-Webhook-Timestamp`. The sandbox deliberately never fabricates settlement success.

## APIs and security

Business APIs require OAuth2 bearer JWTs. JWT `sub` is the patient UUID; `clinic_ids` is an array used for clinic object
scope. Supported authorities are `ROLE_PATIENT`, `ROLE_CLINIC_STAFF`, `ROLE_DOCTOR`, `ROLE_ADMIN`, and
`ROLE_SUPPORT_READ_ONLY`. Financial mutations require `Idempotency-Key`; reuse with a different canonical request
returns RFC 9457 conflict details. Webhooks do not use JWT and authenticate with provider signatures.

OpenAPI is exposed at `/swagger-ui.html`; probes are `/actuator/health/liveness` and `/actuator/health/readiness`;
Prometheus metrics are `/actuator/prometheus`.

## Provider integration boundary

`SandboxPaymentGateway` is functional for deterministic local tests. `ProviderHttpPaymentGateway` fails closed because
no real provider or documentation was supplied. To enable production, implement only documented endpoints, idempotency
semantics, status mapping, signature canonicalization, timestamp rules, merchant validation, and refund behavior inside
that adapter. Do not infer these from the sandbox contract.

## Reliability model

Database work and provider network calls are separate. `SUBMISSION_UNKNOWN` blocks another attempt until reconciliation.
PostgreSQL row locks protect attempt and refund invariants. Webhooks use a unique provider event inbox; appointment
notifications use a transactional outbox with at-least-once delivery. Schedulers use ShedLock and claim batches using
`FOR UPDATE SKIP LOCKED`.

Outbox consumers must deduplicate event IDs. Configure alerts for unknown attempts, review-required payments, invalid
signatures, webhook failures, reconciliation mismatches, outbox backlog/age, refund failures and circuit-breaker
opening.

## Privacy and compliance boundary

The service stores amounts, provider references, status and sanitized errors. It does not accept or store UPI PINs, bank
credentials or full authentication data. QR/action data is returned transiently and not persisted. Using UPI does not by
itself establish PCI DSS compliance; deployment owners must assess the real provider-hosted flow and all data actually
handled.

Architecture decisions are under `docs/adr`.

## Google, Microsoft, and Apple login

Start an authorization-code login through one of these endpoints:

```text
GET /api/v1/auth/oauth2/google
GET /api/v1/auth/oauth2/microsoft
GET /api/v1/auth/oauth2/apple
```

The final path segment is the provider registration name, not the OAuth client ID. For example, use
`/api/v1/auth/oauth2/google`; never use `/api/v1/auth/oauth2/<GOOGLE_CLIENT_ID>`.

Register these callback URLs with the providers:

```text
{publicBaseUrl}/login/oauth2/code/google
{publicBaseUrl}/login/oauth2/code/microsoft
{publicBaseUrl}/login/oauth2/code/apple
```

After provider authentication and callback validation, the callback returns the standard JSON `AuthResponse`, including
the Clinic Pulse bearer JWT. Responses use `Cache-Control: no-store`.

Configure provider credentials through the variables documented in `.env.example`. Use a tenant-specific Microsoft
tenant ID in production. `APPLE_CLIENT_SECRET` is Apple's signed client-secret JWT; generate and rotate it from the
Apple private key using Apple's current documented procedure. Never commit the Apple private key or generated production
secret.

For Google, create an **OAuth 2.0 Client ID** with application type **Web application**, configure the exact authorized
redirect URI (for local development, normally
`http://localhost:8080/login/oauth2/code/google`), and export the resulting `GOOGLE_CLIENT_ID` and
`GOOGLE_CLIENT_SECRET` before starting Spring Boot. A `.env` file is not loaded automatically by
`mvn spring-boot:run` or `./gradlew bootRun`; source it or configure the variables in the IDE/run environment. Google
requires an exact redirect URI match. An `invalid_client` response means the configured client does not exist, was
deleted, or the ID/secret pair does not match. Rotate any credential that has been committed or shared.

External identities are keyed by provider and immutable provider subject. A matching email never automatically links an
OAuth identity to an existing password account. Such users receive `409 OAUTH_ACCOUNT_LINK_REQUIRED` and must use an
authenticated account-linking workflow.
