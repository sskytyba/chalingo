---
status: Accepted
owner: "Serhii Skytyba"
reviewers: []
updated_at: "2026-12-21"
feature_size: n/a
stage: "00"
ticket: n/a
---

# 0010 — Write the MCP server in Java on the official MCP Java SDK

- **Status:** Accepted, supersedes the MCP part of [0008](0008-use-java-spring-typescript-and-swiftui.md)
- **Date:** 2026-12-21
- **Deciders:** Serhii Skytyba

## Context

ADR 0008 put `services/mcp` on TypeScript, mainly because the MCP Apps package for screens in chat is written for TypeScript. The server is still a skeleton with one `ping` tool, so a change of language now costs almost nothing. On the protocol level, an MCP Apps screen is a `ui://` resource with an HTML MIME type and a reference to it in the tool's `_meta`. Any MCP SDK can serve that, so the TypeScript package is a convenience, not a requirement.

## Decision drivers

- One person runs the project: the fewer toolsets on the backend, the better.
- MCP holds no business rules (ADR 0006): it maps tools to the core HTTP API.
- The build is reproducible from the repository.
- The team already runs an MCP project on the official Java SDK without Spring AI.

## Considered options

1. **Keep TypeScript**: the MCP Apps helpers out of the box and a shared pnpm workspace with web, but a second backend toolset
2. **Java on the official MCP Java SDK (`mcp-core`, `mcp-json-jackson3`)**: the same Maven, JDK and Spring Boot as core and identity, a stateless servlet transport at `/mcp`; MCP Apps screens are served by hand
3. **Java on the Spring AI MCP server starter**: annotations and autoconfiguration, but a large framework for a thin server and one more version to keep in step with Spring Boot

## Decision outcome

**Chosen:** option 2. `services/mcp` is a Maven module of the root build, a Spring Boot web app with `HttpServletStatelessServerTransport` registered as a servlet at `/mcp`. Every `SyncToolSpecification` bean becomes a tool. The SDK version is pinned in the root pom through `mcp-bom`.

## Consequences

**Positive**
- All backend services share one language, one build and one test runner; `make test` and `make lint` run MCP through Maven.
- A tool can use the same HTTP and JSON libraries as core and identity.

**Negative**
- MCP Apps screens get no ready helpers: the server registers the `ui://` resource and the tool `_meta` itself, and the screen's HTML is built with the web toolchain.
- The core API client for MCP is a Java client, generated from `contracts/openapi/` or written on `RestClient`, separate from the TypeScript client of web.

**Neutral**
- The product still has three languages: Java, TypeScript (web) and Swift (iOS).
- The MCP server stays stateless: core holds the game state.

## Links

- [Architecture map](../architecture-map.md)
- Supersedes part of: [0008-use-java-spring-typescript-and-swiftui](0008-use-java-spring-typescript-and-swiftui.md)
- Related: [0006-treat-web-mcp-and-ios-as-equal-clients](0006-treat-web-mcp-and-ios-as-equal-clients.md)
