# ADR 0003: Provider webhooks are authoritative

Accepted. Client redirects never settle a payment. Exact bytes are authenticated before parsing; a normalized event and
raw-payload hash are durably deduplicated before asynchronous processing. Reconciliation is the alternate authority.
