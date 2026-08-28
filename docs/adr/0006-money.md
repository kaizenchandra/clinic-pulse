# ADR 0006: Minor-unit money persistence

Accepted. PostgreSQL stores signed 64-bit minor units with currency and constraints. API decimal conversion uses `BigDecimal` with exact rounding; floating point is prohibited.
