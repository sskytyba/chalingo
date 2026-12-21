# Architecture in brief

Full map: [docs/architecture-map.md](docs/architecture-map.md). Reasons for decisions: [docs/adr/](docs/adr/). Events and glossary: [docs/bc-map.md](docs/bc-map.md).

## Style

- Two backend services: `services/identity` (accounts, guests, OAuth) and `services/core`, a modular monolith with seven contexts.
- `apps/web`, `services/mcp`, `apps/ios` are equal API clients. They have no business rules.
- Inside a context the style is Clean; in simple contexts it is reduced to Layered (ADR 0009).

| Contexts | Packages | Dependency direction |
|---|---|---|
| Participation, Judging | domain/app/infra | infra → app → domain |
| Identity, Challenges, Rewards, Notifications, Moderation, Billing | handler/service/repo | handler → service → repo |

## Dependency rule

1. A core context imports only its own packages and `shared`. Other contexts learn about changes from events.
2. The only exception: `participation.app` may import `challenges.api` to take the terms at the moment of consent. Domain gets the terms already copied. The layer is checked in review; Modulith sees only the module.
3. `domain` does not depend on `app`, `infra` or Spring. `app` does not depend on `infra`.
4. `handler` does not reach `repo` past `service`. A lower layer does not know about an upper one.
5. `shared` depends on no context and has no business logic.
6. Services do not read another service's database; a core module reads only its own schema.

`make lint` checks rules 1–5, except "no business logic" and the layer in rule 2. Those, like rule 6, are kept in review.

## Where each kind of logic lives

| What | Where |
|---|---|
| Game rule | `participation/domain`, `judging/domain`; a test without Spring first |
| Use case (transaction, order of steps) | `app` or `service` |
| HTTP handler, event listener | `infra` or `handler` |
| Repository interface or port | `domain` or `app`, implementation in `infra`; Layered has no separate interfaces |
| Event class, `UserId`, UUIDv7 generator | `shared` |
| Content of a hidden reward | only `rewards` |
| API and inter-service event schema | `contracts/` |
| New action in chat | a tool in `services/mcp` on top of the existing API |
| Migration | `src/main/resources/db/migration/`, a down file with the same name in `src/test/resources/db/down/` |

## Events

- In core: publish in the same transaction as the data change, listen via `@ApplicationModuleListener`.
- Between services: a log in Postgres (`event_publication`) → Redis Streams. The consumer drops duplicates by `eventId`.

Who publishes and who listens (full list in docs/bc-map.md):

| Event | Publishes | Listens |
|---|---|---|
| `ParticipationStarted` | Participation | Judging, Notifications |
| `CounterTermsProposed` | Participation | Notifications |
| `ProofSubmitted` | Judging | Moderation |
| `ProofAccepted` | Judging | Participation |
| `ProofEscalatedToJudge`, `RedoRequested`, `JudgeTimedOut` | Judging | Notifications |
| `AchievementEarned`, `ParticipationCompleted` | Participation | Rewards |
| `RewardRevealed` | Rewards | Notifications |
| `GuestBecameAccount` (between services) | Identity | Participation |
| `UserBlocked` (between services) | Moderation | Identity |
