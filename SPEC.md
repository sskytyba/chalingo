# First version specification

Sources: [README.md](README.md) (idea) and [docs/bc-map.md](docs/bc-map.md) (boundaries, events, glossary). If they disagree, bc-map.md wins.

## Hypothesis

Pairs carry a participation through to the reward handover and start the next challenge.

## Goals

- The author creates a challenge: goals, the proof for them, a judge, a reward.
- The performer gets an invitation by link or QR, accepts the terms, declines, or proposes their own.
- After consent the terms are fixed.
- A human judge accepts a proof with one tap or asks for "a bit more".
- When the goals are closed, the reward is revealed, and the giver confirms the handover.

## Non-goals

- AI judges. OWN_AI through MCP is the next step, PLATFORM_AI with appeal and Billing after it.
- Payment model: a separate discussion.
- A guarantee that a photo was taken with the camera and not faked: web cannot ensure this.
- A shared User model. Each context has its own name, only `UserId` is shared.

## Key decisions

| Decision | Where justified |
|---|---|
| Identity separate, the other seven contexts in the core monolith | [ADR 0001](docs/adr/0001-split-identity-from-core-monolith.md) |
| Contexts talk through events, a machine checks the boundaries | [ADR 0002](docs/adr/0002-enforce-module-boundaries-with-modulith.md) |
| Postgres for data, Redis only for cache, limits and queues | [ADR 0003](docs/adr/0003-use-postgres-per-service-with-flyway.md), [ADR 0004](docs/adr/0004-deliver-service-events-through-outbox-and-redis-streams.md) |
| Web, MCP and iOS are equal clients; web first | [ADR 0006](docs/adr/0006-treat-web-mcp-and-ios-as-equal-clients.md) |
| The judge kind is fixed in Terms and does not change | [ADR 0007](docs/adr/0007-support-three-judge-kinds.md) |
| Start with Participation and a minimal Challenges | [bc-map.md](docs/bc-map.md) |

## Acceptance criteria

1. The author creates a challenge with at least one goal, a proof rule, a judge and a reward.
2. Through the link the performer sees the offer, including who judges.
3. The performer can accept the terms, decline them or propose their own.
4. After `ParticipationStarted`, changes to the challenge do not change the terms of the active participation.
5. The performer submits proofs through the camera in web or iOS.
6. The judge accepts a proof (`ProofAccepted`) or asks for more (`RedoRequested`). The "a bit more" request does not fail the participation.
7. An accepted proof closes a goal. When all are closed, `ParticipationCompleted` happens.
8. Before `RewardRevealed`, no API or MCP response and no log entry gives the performer the content of a hidden reward; they see only that it exists.
9. The giver confirms the handover (`RewardHandedOver`).
10. If the judge stays silent, `JudgeTimedOut` fires and the participation does not hang.
11. The proof photo is deleted after the final verdict.

## Open questions

Do not guess; decide before the relevant feature:

- How far a guest can go without an account, and which context owns `InvitationOpened`.
- What happens after `ParticipationExpired`.
- Which fallback path `JudgeTimedOut` triggers, and after how long.
- Whether part of the reward is revealed at a stage (`AchievementEarned`), or only at the end.
