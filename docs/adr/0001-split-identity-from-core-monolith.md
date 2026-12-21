---
status: Accepted
owner: "Serhii Skytyba"
reviewers: []
updated_at: "2026-12-21"
feature_size: n/a
stage: "00"
ticket: n/a
---

# 0001 — Move Identity into a separate service, keep the other contexts in the core monolith

- **Status:** Accepted
- **Date:** 2026-12-21
- **Deciders:** Serhii Skytyba

## Context

We need an architecture that can handle web, iOS, MCP and a paid AI judge. At first we considered separate sign-up and challenge services and a monolith for performing, judging and rewards. One person writes everything with an agent.

## Decision drivers

- A challenge can be accepted only together with the current terms from Challenges.
- The challenge model will change often.
- Identity serves all clients and has a narrow boundary with the rest.

## Considered options

1. **One monolith**: simplest, but the OAuth server and the game share a release and a database
2. **Identity separate, core as a monolith**: one network boundary where links are fewest
3. **Identity, Challenges and the game monolith separate**: independent releases, but consent to a challenge depends on the network

## Decision outcome

**Chosen:** Identity separate, core as a monolith. Only two events cross between services, and consent to a challenge stays a local call.

## Consequences

**Positive**
- An Identity outage does not stop the game for those who already have a valid token.
- Challenges can be moved out later along the existing module boundary.

**Negative**
- Two builds, two databases and asynchronous events from the start.
- The seven core contexts are released together.

**Neutral**
- Everything lives in one monorepo.

## Links

- [Architecture map](../architecture-map.md)
- [Bounded context map](../bc-map.md)
- Related: [0002-enforce-module-boundaries-with-modulith](0002-enforce-module-boundaries-with-modulith.md)
- Related: [0004-deliver-service-events-through-outbox-and-redis-streams](0004-deliver-service-events-through-outbox-and-redis-streams.md)
