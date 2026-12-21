---
status: Accepted
owner: "Serhii Skytyba"
reviewers: []
updated_at: "2026-12-21"
feature_size: n/a
stage: "00"
ticket: n/a
---

# 0003 — Store data in PostgreSQL with a separate database per service

- **Status:** Accepted
- **Date:** 2026-12-21
- **Deciders:** Serhii Skytyba

## Context

Everything that must be persisted has to live in Postgres. Context boundaries must hold in the data too, otherwise modules get coupled through tables.

## Decision drivers

- Owner requirement: Postgres for persistent data.
- A service or module can be moved out without untangling tables.
- Participation terms are immutable after consent.

## Considered options

1. **Database per service, schema per context, Spring Data JDBC**: explicit boundaries and simple immutable objects
2. **The same with JPA**: more built-in features, but hidden queries and change tracking
3. **One database for all services**: easier to start, but services are easily coupled through queries

## Decision outcome

**Chosen:** Database per service, schema per context, Spring Data JDBC, Flyway and UUIDv7 created by the application.

## Consequences

**Positive**
- Boundaries are visible in the data.
- The ID is known before the write and ordered by time.

**Negative**
- A report across several contexts cannot be done with one JOIN.
- Flyway Community has no undo; we roll back with a new migration.

**Neutral**
- Locally both databases live on one Postgres server.

## Links

- [Architecture map](../architecture-map.md)
- [Bounded context map](../bc-map.md)
- Related: [0001-split-identity-from-core-monolith](0001-split-identity-from-core-monolith.md)
