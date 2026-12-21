---
status: current
mode: greenfield-bootstrap
updated_at: "2026-12-21"
reflects_commit: "52e321d"
---

# Architecture map — chalingo

> The skeleton is built; there is no business logic yet. The layers, features and links between services below are the target.
> [bc-map.md](bc-map.md) describes the contexts, events and glossary; [adr/](adr/) gives the reasons for decisions. The `UNKNOWN` marker means there is no decision yet and it must not be guessed.

## Stack

Versions checked in Maven Central, npm and locally on 2026-12-21. Reasons for the choice are in [ADR 0008](adr/0008-use-java-spring-typescript-and-swiftui.md) and, for MCP, [ADR 0010](adr/0010-write-mcp-server-in-java.md).

| Part | Technologies |
|---|---|
| `services/core`, `services/identity` | Java 25, Spring Boot 4.2.1, Spring Data JDBC, Flyway, Maven Wrapper |
| Boundaries in core | Spring Modulith 2.2.0 (built against Boot 4.2.0, works with 4.2.1, verified by skeleton tests), ArchUnit 1.5.1 |
| Sign-in | `spring-boot-starter-security-oauth2-authorization-server` |
| `apps/web` | TypeScript, Next.js 16, pnpm via corepack |
| `services/mcp` | Java 25, Spring Boot 4.2.1, official MCP Java SDK 2.2.1 (`mcp-core`, `mcp-json-jackson3`), stateless Streamable HTTP at `/mcp`. Screens in chat (MCP Apps) are `ui://` resources the server registers itself, starting with the first screen |
| `apps/ios` | SwiftUI, Xcode 27, iOS 26+ |
| Data | PostgreSQL 18, Redis, S3-compatible storage for photos (product UNKNOWN) |
| Tests | JUnit, Testcontainers 2.0.5 for integration tests |

Commands from the root: `make dev`, `make test`, `make lint`. There are also `make test-unit` (no Docker), `make test-integration` (with Docker), `make ci`, `make test-ios` and `make down`. `make test` runs unit and integration, but not iOS.

## C4 — target system

```mermaid
C4Container
    title Chalingo, target containers
    Person(player, "Player", "Author, performer, judge or giver")
    System_Ext(chat, "User's AI chat", "Claude or another MCP client")
    System_Ext(llm, "LLM API", "Model for PLATFORM_AI")
    Container(web, "apps/web", "Next.js", "Invitation and the whole game path in the browser")
    Container(ios, "apps/ios", "SwiftUI", "Native client")
    Container(mcp, "services/mcp", "Spring Boot, MCP Java SDK", "Game in chat, OWN_AI")
    Container(identity, "services/identity", "Spring Boot", "Accounts, guests, OAuth")
    Container(core, "services/core", "Spring Boot, Spring Modulith", "Seven game contexts")
    ContainerDb(identitydb, "identity db", "PostgreSQL", "Accounts, guests, sessions")
    ContainerDb(coredb, "core db", "PostgreSQL", "Schema per context, event log")
    ContainerDb(redis, "Redis", "Redis", "Cache, rate limits, Streams")
    ContainerDb(photos, "Photo storage", "S3 API", "Proof photos")
    Rel(player, web, "Plays")
    Rel(player, ios, "Plays")
    Rel(player, chat, "Plays via chat")
    Rel(chat, mcp, "MCP")
    Rel(chat, identity, "OAuth")
    Rel(web, identity, "OAuth")
    Rel(ios, identity, "OAuth")
    Rel(web, core, "HTTP API")
    Rel(ios, core, "HTTP API")
    Rel(mcp, core, "HTTP API")
    Rel(identity, identitydb, "JDBC")
    Rel(core, coredb, "JDBC")
    Rel(identity, redis, "Events, rate limits")
    Rel(core, redis, "Events, cache, AI judge queue")
    Rel(core, photos, "S3 API")
    Rel(core, llm, "HTTPS")
```

## Module inventory

Core base package: `com.chalingo.core`. For the modules below the path is `services/core/src/main/java/com/chalingo/core/<module>`.

| Module | Path | Layers | Responsibility |
|---|---|---|---|
| Identity | `services/identity`, `com.chalingo.identity` | handler/service/repo | accounts, guests, sign-in, OAuth |
| Challenges | `challenges` | handler/service/repo, `api` | challenge setup, templates |
| Participation | `participation` | domain/app/infra | consent, terms, progress, achievements |
| Judging | `judging` | domain/app/infra | proofs, verdicts, appeal, photo deletion |
| Rewards | `rewards` | handler/service/repo | reward content, reveal, handover |
| Notifications | `notifications` | handler/service/repo | notifications and reminders |
| Moderation | `moderation` | handler/service/repo | reports, blocks, upload checks |
| Billing | `billing` | handler/service/repo (tentative) | PLATFORM_AI payment, model UNKNOWN |
| shared (not a context) | `shared` | none | `UserId`, event classes, UUIDv7 generator |

In the skeleton the modules are empty: `package-info.java` and `README.md`. Layer classes appear with the first feature.

## Conventions

- **Module boundaries:** each module has `@ApplicationModule` with `allowedDependencies = {"shared"}`. The only exception: Participation also has `"challenges::api"`, and only `participation.app` imports it (checked in review). `ApplicationModules.verify()` is part of `make lint`.
- **Context structure:** [bc-map.md](bc-map.md) defines which packages a context has: domain/app/infra for Participation and Judging, handler/service/repo for the rest.
- **Layer style:** Clean. Dependencies point only inward (infra → app → domain); `domain` does not depend on Spring. Domain or app declares repository and port interfaces; infra provides the implementation, along with HTTP handlers and event listeners. In handler/service/repo contexts this simplifies to Layered: handler → service → repo. ArchUnit checks the direction in `make lint`. Reasons are in [ADR 0009](adr/0009-apply-clean-layers-and-simplify-to-layered.md).
- **Events in core:** published in the same transaction as the data change. A listener has `@ApplicationModuleListener`. Undelivered events stay in the Modulith publication log in Postgres.
- **Events between services:** a log listener writes the event to a Redis Stream and completes only after a successful write. The consumer reads through a consumer group and drops duplicates by `eventId`. Schemas live in `contracts/events/`. There are two such events now: `GuestBecameAccount` and `UserBlocked`.
- **Judges:** `JudgeKind` is in Terms. HUMAN and OWN_AI call the same verdict scenario; PLATFORM_AI works through a port in `judging.domain`. Verdict stores who issued it.
- **Sign-in:** services verify the JWT signature themselves. The token `sub` is the `UserId`. MCP permissions are set by separate OAuth scopes. Access tokens are short-lived so a block takes effect quickly.
- **HTTP errors:** `application/problem+json` (RFC 9457) with a stable `code` field.
- **IDs:** UUIDv7, created by the application. The same ID is visible externally.
- **Database access:** Spring Data JDBC. Foreign keys between context schemas are forbidden; links are by ID only.
- **Migrations:** Flyway, `src/main/resources/db/migration/V<NNN>__<verb>_<entity>.sql`, one sequence per service. Flyway Community has no undo: only up goes into the live folder, and a down file with the same name lives in `src/test/resources/db/down/`; an integration test checks it.
- **Tests:** domain rules without Spring, database or HTTP. Integration tests have the `integration` tag and use Testcontainers.
- **API:** the spec lives in `contracts/openapi/`; TypeScript, Swift and, for MCP, Java clients are generated from it.
- **Secrets:** only `.env`; names without values in `.env.example`.

## Datastores

| Store | Owner | Purpose | Constraints |
|---|---|---|---|
| PostgreSQL `identity` | identity | accounts, guests, sessions, event log | core does not access it |
| PostgreSQL `core` | core | schema per context, event log | a module reads only its own schema |
| Redis | both | cache, rate limits, Streams, PLATFORM_AI queue | losing Redis loses no game data |
| S3-compatible | Judging | proof photos | access via short-lived links, deletion after the final verdict |

## Frontend / UI foundation

There are no screens yet.

- **Clients:** `apps/web` first, then `services/mcp`, then `apps/ios`. Web covers the performer's whole path, because the performer may have Android.
- **Invitations:** the server renders the page so messengers show a link preview.
- **Sign-in tokens:** web keeps them in httpOnly cookies on the Next.js side.
- **Proofs:** captured only in web or iOS. Chat gives a capture link, because it cannot confirm the photo was taken with the camera.
- **Design system, tokens, styles, components:** UNKNOWN; `/sdlc:design-system` decides before the first screen.

## Where things live

- Simple setup or CRUD → the context module with handler/service/repo.
- Game rule → `participation/domain` or `judging/domain`, test without Spring first.
- New reaction to an event → listener in the reacting module, event class in `shared`.
- New action in chat → tool in `services/mcp` on top of the existing API.
- There is no code example yet. The first feature is planned to be Participation with minimal Challenges.

## Constraints & known tech-debt

- The hidden reward does not reach API responses, logs or MCP for the performer before `RewardRevealed`.
- OWN_AI cannot be triggered from our side, so reminders and `JudgeTimedOut` are needed.
- Web does not guarantee the photo was taken with the camera. We must not promise protection against forgery.
- PLATFORM_AI needs separate tests for commands written on photos.
- Appeal and photo deletion are linked: the photo is needed while an appeal is possible.
- UNKNOWN: payment model (separate discussion), appeal deadline, limits for a guest without an account, consequence of `ParticipationExpired`, owner of `InvitationOpened`, hosting, git hosting and CI, LLM model.

## Reconciliation with the authored docs

`AGENTS.md` (imported by `CLAUDE.md`) and `docs/bc-map.md` are authoritative. On 2026-12-21 they were updated with the owner's consent: two backend services instead of one monolith, Billing added, three judge kinds, `AppealRequested` and the `ParticipationStarted` → Judging link. There are no discrepancies with the map.
