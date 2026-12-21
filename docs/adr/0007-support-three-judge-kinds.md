---
status: Accepted
owner: "Serhii Skytyba"
reviewers: []
updated_at: "2026-12-21"
feature_size: n/a
stage: "00"
ticket: n/a
---

# 0007 — Support three judges: a human, the human's own AI and our AI

- **Status:** Accepted
- **Date:** 2026-12-21
- **Deciders:** Serhii Skytyba

## Context

A friend can judge in person or hand it to their own Claude and not pay us. At the same time, we need a fair, independent judge from us, for money. The difference between them affects the terms, the verdict and photo storage.

## Decision drivers

- Both sides must know who judges before the start.
- A paid verdict cannot depend on either side.
- The server cannot run the user's AI.

## Considered options

1. **Three judge kinds in Terms**: one verdict process with different control rules
2. **Only a human and the human's AI**: no model costs, but no neutral judge
3. **Only our AI**: the same experience, but every game is paid for by someone

## Decision outcome

**Chosen:** Three judge kinds: HUMAN, OWN_AI, PLATFORM_AI. The kind is fixed in Terms; PLATFORM_AI works through a port in `judging.domain`.

## Consequences

**Positive**
- The game stays free with a friend as judge.
- The model can be replaced, or a stub plugged in for tests.

**Negative**
- Three sets of rules to test.
- PLATFORM_AI photos are kept until the appeal ends, so longer.
- Model costs and protection against commands embedded in photos.

**Neutral**
- Launch order: HUMAN, OWN_AI, then PLATFORM_AI together with Billing.
- The payment model is not decided by this ADR; it waits for a separate discussion.

## Links

- [Architecture map](../architecture-map.md)
- [Bounded context map](../bc-map.md)
- Related: [0006-treat-web-mcp-and-ios-as-equal-clients](0006-treat-web-mcp-and-ios-as-equal-clients.md)
