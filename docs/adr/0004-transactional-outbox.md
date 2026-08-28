# ADR 0004: Transactional outbox

Accepted. Payment state and integration events commit atomically. Publishers claim with `SKIP LOCKED`, deliver at least
once, and consumers must deduplicate event UUIDs.
