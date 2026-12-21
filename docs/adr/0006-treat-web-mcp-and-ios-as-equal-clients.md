---
status: Accepted
owner: "Serhii Skytyba"
reviewers: []
updated_at: "2026-12-21"
feature_size: n/a
stage: "00"
ticket: n/a
---

# 0006 — Make web, MCP and iOS equal clients of one API

- **Status:** Accepted
- **Date:** 2026-12-21
- **Deciders:** Serhii Skytyba

## Context

Invitations are opened from a messenger without the app, and some players use Android. The owner expects users to play in chats more and more, so MCP with its own screens competes with web and iOS.

## Decision drivers

- A guest must see the invitation right away from the link.
- Game rules must not diverge between clients.
- Camera capture, QR and animations are needed on the phone.

## Considered options

1. **Next.js, MCP in TypeScript, SwiftUI**: the best capabilities of each platform, three clients
2. **React Native for web and iOS**: more shared code, but weaker invitation pages and harder camera access
3. **Only web and MCP**: least work, but no native camera and no notifications

## Decision outcome

**Chosen:** Next.js, MCP in TypeScript and SwiftUI. Order: web, MCP, iOS. Rules stay in core; clients are generated from OpenAPI. MCP is later moved to Java by [ADR 0010](0010-write-mcp-server-in-java.md); the client roles do not change.

## Consequences

**Positive**
- Invitation previews and the full path for Android through web.
- We test the chat hypothesis before costly iOS development.

**Negative**
- Two languages on the front end and separate screens for iOS.
- A proof from a chat is captured through a link in web or iOS.

**Neutral**
- The design system is chosen separately before the first screen.

## Links

- [Architecture map](../architecture-map.md)
- [Bounded context map](../bc-map.md)
- Related: [0005-build-identity-on-spring-authorization-server](0005-build-identity-on-spring-authorization-server.md)
- Related: [0007-support-three-judge-kinds](0007-support-three-judge-kinds.md)
