---
status: Accepted
owner: "Serhii Skytyba"
reviewers: []
updated_at: "2026-12-21"
feature_size: n/a
stage: "00"
ticket: n/a
---

# 0002 — Check module boundaries with Spring Modulith and ArchUnit

- **Status:** Accepted
- **Date:** 2026-12-21
- **Deciders:** Serhii Skytyba

## Context

Core contexts cannot import each other, except for terms from Challenges. A listener needs the event class, so events need a place outside the contexts.

## Decision drivers

- A machine must check the boundaries (CLAUDE.md).
- An event must not get lost after an application crash.
- A direct import of another context is forbidden.

## Considered options

1. **Spring Modulith and ArchUnit, events in shared**: ready-made module checks and event log
2. **ArchUnit only**: fewer dependencies, but we write the rules and the log ourselves
3. **Separate Maven modules**: the compiler holds the boundaries, but nine builds for still-empty contexts

## Decision outcome

**Chosen:** Spring Modulith and ArchUnit. Modulith checks context boundaries, ArchUnit checks the domain/app/infra layers, events live in `shared`.

## Consequences

**Positive**
- A boundary violation breaks `make lint`.
- An undelivered event can be retried.

**Negative**
- The `shared` package can grow, so business logic in it is forbidden.
- Core depends on the Modulith release cycle.

**Neutral**
- Events are a public contract between modules; changing them affects all listeners.

## Links

- [Architecture map](../architecture-map.md)
- [Bounded context map](../bc-map.md)
- Related: [0001-split-identity-from-core-monolith](0001-split-identity-from-core-monolith.md)
- Layer style inside a context: [0009-apply-clean-layers-and-simplify-to-layered](0009-apply-clean-layers-and-simplify-to-layered.md)
