---
status: Accepted
owner: "Serhii Skytyba"
reviewers: []
updated_at: "2026-12-21"
feature_size: n/a
stage: "00"
ticket: n/a
---

# 0005 — Build Identity on Spring Authorization Server

- **Status:** Accepted
- **Date:** 2026-12-21
- **Deciders:** Serhii Skytyba

## Context

Web, iOS and third-party AI chats must sign in through one service. MCP clients connect through OAuth, and a guest opens an invitation before having an account.

## Decision drivers

- MCP needs OAuth with limited permissions.
- The guest and the guest's conversion into an account are part of the product.
- One stack for the Java services.

## Considered options

1. **Spring Authorization Server**: OAuth inside our own service, guests handled by our logic
2. **Keycloak**: a lot ready-made, but a separate system, and guests fit in worse
3. **Cloud provider**: fastest start, but a paid dependency and someone else's guest model

## Decision outcome

**Chosen:** Spring Authorization Server, because it gives OAuth without a separate system and keeps guests under our control.

## Consequences

**Positive**
- One stack and one guest model.
- MCP permissions are set as separate scopes.

**Negative**
- We are responsible for sign-in security, keys and account recovery ourselves.
- Registration of third-party MCP clients must be checked with a prototype.

**Neutral**
- The protocol is standard, so replacing the server does not break clients.

## Links

- [Architecture map](../architecture-map.md)
- [Bounded context map](../bc-map.md)
- Related: [0001-split-identity-from-core-monolith](0001-split-identity-from-core-monolith.md)
- Related: [0006-treat-web-mcp-and-ios-as-equal-clients](0006-treat-web-mcp-and-ios-as-equal-clients.md)
