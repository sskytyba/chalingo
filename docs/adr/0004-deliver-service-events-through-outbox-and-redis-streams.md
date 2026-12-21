---
status: Accepted
owner: "Serhii Skytyba"
reviewers: []
updated_at: "2026-12-21"
feature_size: n/a
stage: "00"
ticket: n/a
---

# 0004 — Deliver events between services through an outbox and Redis Streams

- **Status:** Accepted
- **Date:** 2026-12-21
- **Deciders:** Serhii Skytyba

## Context

Redis is a required part of the system for cache and fast queues. `GuestBecameAccount` and `UserBlocked` cross the service boundary, and they must not be lost.

## Decision drivers

- Owner requirement: Redis for cache and queues.
- Losing Redis must not lose game data.
- There are only two events between services right now.

## Considered options

1. **Outbox in Postgres and Redis Streams**: durable write, delivery through the existing Redis
2. **Redis Pub/Sub**: simplest, but the event is gone if no listener is present
3. **Kafka**: reliable delivery, but another heavy system for two events

## Decision outcome

**Chosen:** Outbox and Redis Streams. The log is the Spring Modulith event publication log table; completion happens only after the write to the Stream.

## Consequences

**Positive**
- No new infrastructure.
- An event can be resent after a failure.

**Negative**
- There is no ready-made link between Modulith and Redis Streams; we write a small bridge ourselves.
- Delivery can happen more than once; the consumer drops duplicates by `eventId`.

**Neutral**
- The PLATFORM_AI queue can also be rebuilt from the proof state in Postgres.

## Links

- [Architecture map](../architecture-map.md)
- [Bounded context map](../bc-map.md)
- Related: [0002-enforce-module-boundaries-with-modulith](0002-enforce-module-boundaries-with-modulith.md)
- Related: [0003-use-postgres-per-service-with-flyway](0003-use-postgres-per-service-with-flyway.md)
