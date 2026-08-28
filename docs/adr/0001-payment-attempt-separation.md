# ADR 0001: Separate payment obligations from attempts

Accepted. A payment represents the appointment balance and price snapshot; attempts represent individual provider
submissions. Retries create attempts under the same obligation, preventing duplicate financial obligations and
preserving provider history.
