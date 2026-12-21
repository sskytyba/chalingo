---
status: Accepted
owner: "Serhii Skytyba"
reviewers: []
updated_at: "2026-12-21"
feature_size: n/a
stage: "00"
ticket: n/a
---

# 0009 — Apply the Clean style, and simplify it to Layered in simple contexts

- **Status:** Accepted
- **Date:** 2026-12-21
- **Deciders:** Serhii Skytyba

## Context

`docs/bc-map.md` defines a context's structure, that is, its set of packages: domain/app/infra or handler/service/repo. It does not say which way dependencies may point or where interfaces are declared. That is a second, separate axis: the layer style.

## Decision drivers

- Participation and Judging rules are tested without a database or HTTP.
- The AI model and photo storage in Judging will change.
- Simple contexts are not made more complex (AGENTS.md).
- A machine must check the dependency direction.

## Considered options

1. **Clean, simplified to Layered in simple contexts**: isolation where there are rules, and minimal code everywhere else
2. **Clean in all contexts**: one style, but extra interfaces and mappings for plain persistence
3. **Layered in all contexts**: least code, but game rules depend on the database

## Decision outcome

**Chosen:** Clean, simplified to Layered in simple contexts. In domain/app/infra, dependencies point only inward: infra → app → domain. domain or app declares repository and port interfaces; infra provides the implementations. HTTP handlers and event listeners also live in infra. In handler/service/repo, handler → service → repo applies, with no separate interfaces just for layering.

## Consequences

**Positive**
- Game rules are tested with port stubs.
- The model or storage changes only in infra.
- Simple contexts stay simple.

**Negative**
- The repository has two styles, so you must know a context's structure before changing it.
- Clean contexts have more interfaces and more mappings between domain and database records.
- In Layered, service is tied to repo, so tests with a database are needed more often there.

**Neutral**
- Structure and style are different axes: bc-map.md says which packages a context has; this ADR says how they depend on each other.
- If a simple context grows rules, we first change its structure in bc-map.md, and the Clean style follows.
- ADR 0002 describes the boundaries between contexts; this ADR applies only inside a context.

## Links

- [Architecture map](../architecture-map.md)
- [Bounded context map](../bc-map.md)
- Related: [0002-enforce-module-boundaries-with-modulith](0002-enforce-module-boundaries-with-modulith.md)
- Related: [0008-use-java-spring-typescript-and-swiftui](0008-use-java-spring-typescript-and-swiftui.md)
