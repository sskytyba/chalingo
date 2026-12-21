---
status: Accepted
owner: "Serhii Skytyba"
reviewers: []
updated_at: "2026-12-21"
feature_size: n/a
stage: "00"
ticket: n/a
---

# 0008 — Write services in Java and Spring Boot, web and MCP in TypeScript, iOS in SwiftUI

- **Status:** Accepted; the MCP part is superseded by [0010](0010-write-mcp-server-in-java.md): MCP is written in Java
- **Date:** 2026-12-21
- **Deciders:** Serhii Skytyba

## Context

The monorepo holds two backend services, web, an MCP server and an iOS app (ADR 0001, 0006). We need to fix the languages, frameworks and build, because the scaffold, CI and every later feature depend on them. Exact versions are kept in architecture-map.md.

## Decision drivers

- Java 25 and Spring Boot 4 are set in AGENTS.md.
- Module boundaries and sign-in rely on Spring Modulith and Spring Authorization Server (ADR 0002, 0005).
- The invitation page is rendered on the server, and screens in chat need MCP Apps.
- iOS needs the camera, QR and animations.
- The build is reproducible from the repository; one person with an agent runs the project.

## Considered options

1. **Java 25, Spring Boot 4 and Maven Wrapper; TypeScript, Next.js and pnpm; SwiftUI**: native tools of each platform, but three languages
2. **The same with Gradle Wrapper**: faster repeat builds, but the build becomes code and has more ways to do the same thing
3. **Kotlin instead of Java**: shorter code and null safety, but one more language on top of the same Spring
4. **TypeScript for the services too**: one language for backend, web and MCP, but without Spring Modulith and Spring Authorization Server
5. **MCP in Java**: the same stack as the services, but the MCP Apps package for screens in chat is written for TypeScript
6. **React and Vite for web**: simpler build, but server-side rendering for invitation previews has to be added separately
7. **React Native for iOS**: a language shared with web, but harder access to platform capabilities

## Decision outcome

**Chosen:** the first option. It uses the already chosen Spring for boundaries and sign-in, Next.js server-side rendering for invitations, MCP Apps for chat and SwiftUI for the camera. Maven is chosen as a declarative build file that is harder for a person and an agent to get wrong.

## Consequences

**Positive**
- Web and MCP share a language, a pnpm workspace and the generated API client.
- Maven and pnpm come from the repository through the wrapper and corepack.

**Negative**
- Three languages and three toolsets for one person.
- The iOS build needs macOS and Xcode, so it runs as a separate target, not in `make test`.
- Types are not shared between Java, TypeScript and Swift; they must be generated from OpenAPI.

**Neutral**
- JDK, Node, Docker and Xcode are needed globally.
- The design system and component library are not chosen by this ADR.

## Links

- [Architecture map](../architecture-map.md)
- [Bounded context map](../bc-map.md)
- Related: [0001-split-identity-from-core-monolith](0001-split-identity-from-core-monolith.md)
- Related: [0002-enforce-module-boundaries-with-modulith](0002-enforce-module-boundaries-with-modulith.md)
- Related: [0005-build-identity-on-spring-authorization-server](0005-build-identity-on-spring-authorization-server.md)
- Related: [0006-treat-web-mcp-and-ios-as-equal-clients](0006-treat-web-mcp-and-ios-as-equal-clients.md)
