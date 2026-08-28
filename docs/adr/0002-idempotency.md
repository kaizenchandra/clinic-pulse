# ADR 0002: Database-backed scoped idempotency

Accepted. Mutation keys are scoped by principal and operation, atomically claimed with a canonical SHA-256 request hash,
and retain the completed response. Provider idempotency keys remain separate.
