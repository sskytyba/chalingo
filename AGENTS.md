# Chalingo

A game of goals and rewards. What we build: see README.md. Boundaries, events and the glossary are in docs/bc-map.md. Architecture is in docs/architecture-map.md, the reasons for decisions in docs/adr/.

## Stack

- Monorepo. `services/identity`, `services/core` and `services/mcp`: Java 25, Spring Boot 4, Maven Wrapper; mcp on the official MCP Java SDK (ADR 0010). `apps/web`: TypeScript, pnpm, Next.js. `apps/ios`: SwiftUI. `contracts/`: OpenAPI and event schemas.
- `services/core` is a modular monolith: one module per bounded context from docs/bc-map.md, except Identity. A machine checks the boundaries (Spring Modulith and ArchUnit), not just this file.
- PostgreSQL for everything that must be stored: a separate database per service, a separate schema per context in core. Flyway migrations.
- Redis only for cache, limits and queues. Data that must not be lost goes to Postgres first.
- Build tools live in the repository (wrapper, corepack). Only JDK, Node, Docker and Xcode (for iOS) are global.

## Commands

- `make dev` — runs the system locally: Postgres, Redis, core (8080), identity (9000), web (3000), mcp (3001). Needs `.env`: `cp .env.example .env` and fill in `POSTGRES_PASSWORD`. `make down` stops the containers.
- `make test` — all tests except iOS. Separately: `make test-unit` (no Docker), `make test-integration` (with Docker).
- `make lint` — checks module boundaries, TypeScript types and `contracts/`.
- `make ci` — lint and all tests in a row.
- `make test-ios` — iOS test, needs Xcode and an iPhone simulator.

If a command fails, the task is not done.

## Conventions

- Take terms from the glossary in docs/bc-map.md. There is no `User` class: each context has its own name (Account, Author, Participant, Judge, Giver, Guest), only `UserId` is shared.
- Do not use the word "contract" in code; use Participation instead.
- Contexts talk through events. Importing another context's packages is forbidden. Core event classes and `UserId` live in `shared`, with no business logic there. The only exception: at the moment of consent, Participation takes the terms from the public interface of Challenges and stores its own copy.
- The content of a hidden reward lives only in Rewards. Challenges holds only a reference. Before the reveal, no API, MCP included, gives it to the performer.
- Services do not read another service's database. Events between services go through an outbox in Postgres and Redis Streams; the handler must survive a retry.
- MCP, web and iOS are equal API clients. There are no business rules in the clients or in `services/mcp`.
- Context structure from docs/bc-map.md: Participation and Judging have domain/app/infra, the rest handler/service/repo. Do not overcomplicate simple contexts.
- No comments in code, except ones that give information the code itself does not make obvious: why, a constraint, a workaround. Do not restate what the code does.
- Cover new behavior with a test. Test Participation and Judging rules without a database or HTTP.
- Secrets only in `.env`, which does not go into git. Add new variables to `.env.example` without values.
- English is the only language for every file in the repo: code, comments, docs, ADRs, commit messages. The only exception is locale and translation files (UI strings in other languages).

## Architecture

@ARCHITECTURE.md

What may import what:

| From | Allowed | Forbidden |
|---|---|---|
| any core context | its own packages, `shared` | another context's packages |
| `participation.app` | also `challenges.api`, to take the terms at the moment of consent | the rest of `challenges`; participation `domain` and `infra` do not import `challenges.api` |
| `domain` | `shared` | `app`, `infra`, Spring |
| `app` | `domain`, `shared` | `infra` |
| `infra` | `app`, `domain`, `shared` | another context |
| `handler` | `service`, `shared` | `repo` directly |
| `service` | `repo`, `shared` | `handler` |
| `repo` | `shared` | `service`, `handler` |
| `shared` | libraries only | any context |
| `apps/*`, `services/mcp` | service APIs through `contracts/` | service code and databases |

`make lint` checks the Java rules (tests in the `architecture` packages). If it fails, fix the dependency, not the rule: changing a rule needs an ADR.

## Tests and Docker

- Integration tests have `@Tag("integration")` and get Postgres and Redis from Testcontainers.
- Docker here is Rancher Desktop, socket `~/.rd/docker.sock`. Testcontainers does not read the docker context, so the Makefile sets `DOCKER_HOST=unix://~/.rd/docker.sock` and `TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock` (the path inside the VM) for tests itself. Nothing is configured globally. Other values can go into `.env`.
- Without `make` (IDE, `./mvnw`) you must pass these two variables yourself.

## Documents

| What | Where |
|---|---|
| Product idea | `README.md` |
| Goals, non-goals, acceptance criteria of the first version | `SPEC.md` |
| Architecture in brief | `ARCHITECTURE.md` |
| Full architecture map | `docs/architecture-map.md` |
| Contexts, events, glossary | `docs/bc-map.md` |
| Reasons for decisions | `docs/adr/` |
| Scaffold plan | `docs/features/_scaffold/tasks/tasks.json` |
| Purpose of a context | `README.md` in the context folder |
| OpenAPI and event schemas | `contracts/` |
