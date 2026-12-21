# Bounded contexts map

Project: a game of goals and rewards (MVP). There is no code yet; the map is built from the MVP plan and case stories.
Date: 2026-12-21.

## Core concepts

| Term | Meaning |
|---|---|
| Challenge | The central concept of the system. A facade over all the settings that describe what a user wants done, by themselves or by others. |
| Goal | One of the tasks of a challenge. |
| Participation | One performer's participation in a challenge: accepted terms, progress, proofs. |
| Achievement | The result of completing the whole challenge or a part of it (a stage, a group). |

The words "wish", "dare" and "quest" are not model concepts. They are names of templates in the interface.
The word "contract" from the MVP plan is not used in code; Participation is used instead.

## Polysemous word: User

In the plan the single word "user" means six different things.

| Where | Name in code | Fields |
|---|---|---|
| Sign-in and account | Account | email, sign-in method, language |
| Challenge | Author | what they created, which templates they used |
| Participation | Participant | accepted terms, progress, proofs |
| Participation | Judge, Giver | who gives the verdict, who hands over the reward |
| Invitation | Guest | invitation token, no account yet |
| Payment | Subscriber | plan, who it is shared with (the payment model is still under discussion) |

Decision: rename. There is no shared User object with all the fields. Each context has its own name and its own fields; a single identifier `UserId` links them.

Rule: the participant (Participant) is only the performer. The judge and the giver are roles assigned to a participation, not participants.

## Judge kinds

The judge kind (`JudgeKind`) is part of Terms, is fixed at the start of a participation and never changes after that.

| JudgeKind | Who judges | Who controls the verdict |
|---|---|---|
| HUMAN | a person in our app | the judge |
| OWN_AI | the judge's AI (for example, their Claude through MCP), we are not paid | the judge, who can cancel their AI's verdict |
| PLATFORM_AI | our AI on our server, paid | neither side; there is one appeal |

- OWN_AI acts on behalf of the Judge; the person is responsible for the verdict. Verdict stores who exactly gave it.
- We cannot run OWN_AI ourselves: the proof waits until the judge opens the chat. Reminders and `JudgeTimedOut` apply.
- If OWN_AI is chosen, the performer sees in Terms that the photo will go to a third-party AI, and agrees to this before the start.
- PLATFORM_AI starts on its own after `ProofSubmitted`, judges only by the ProofRule from Terms and always gives an explanation. When unsure, it asks for another proof (`RedoRequested`) instead of guessing.
- Text in a photo is part of the proof, not a command for the model.

## Events

A star marks the twelve main ones.

| Event | Context | What happened |
|---|---|---|
| AccountRegistered ★ | Identity | a user created an account |
| GuestBecameAccount | Identity | a guest created an account |
| ChallengeCreated ★ | Challenges | the author set the goals, proof, judge, reward |
| SampleProofAdded | Challenges | the author added a sample proof, AI derived the rule |
| InvitationSent | Challenges | the author sent a link or showed a QR |
| InvitationOpened ★ | unassigned | a guest opened the offer |
| CounterTermsProposed ★ | Participation | the performer proposed their own terms |
| ChallengeDeclined | Participation | the performer declined |
| ParticipationStarted ★ | Participation | the terms are accepted and fixed |
| GoalConfirmed ★ | Participation | a goal is closed |
| AchievementEarned ★ | Participation | the challenge or one of its stages is closed |
| ParticipationCompleted | Participation | all goals are closed |
| ParticipationExpired | Participation | the deadline passed, goals not closed |
| ProofSubmitted ★ | Judging | the performer took a proof with the camera |
| ProofEscalatedToJudge | Judging | OWN_AI was in doubt and passed it to the person |
| RedoRequested ★ | Judging | the judge pressed "a bit more" |
| ProofAccepted | Judging | the proof is accepted |
| JudgeTimedOut ★ | Judging | the judge is silent, the fallback path fired |
| AppealRequested | Judging | a side filed an appeal against a PLATFORM_AI verdict |
| ProofDeleted | Judging | the photo is deleted after the final verdict (when an appeal is no longer possible) |
| RewardRevealed ★ | Rewards | the reward is revealed |
| RewardHandedOver ★ | Rewards | the giver confirmed the handover |
| RevealCardShared | Rewards | the card was shared to stories |
| ReminderSent | Notifications | a reminder was sent |
| ContentReported | Moderation | a report on a proof or a user |
| UserBlocked | Moderation | a user is blocked |

### The event that could not be assigned

`InvitationOpened`. The guest belongs to Identity, the page shows a challenge from Challenges, and opening is the first step towards consent in Participation. Three contexts have an equal claim to it. It will be settled once it is clear how far a guest can go without an account.

## Contexts and glossary

| Context | Responsibility | Terms |
|---|---|---|
| Identity | accounts, guests, sign-in | Account, Guest, UserId, Session |
| Challenges | challenge settings, templates | Challenge, Goal, Author, Template, ProofRule |
| Participation | consent, fixed terms, progress, achievements | Participation, Participant, Terms, Progress, Achievement |
| Judging | proofs, verdicts, AI check, appeal, photo deletion | Proof, Judge, JudgeKind, Verdict, Redo, Escalation, Appeal |
| Rewards | reward content, reveal, handover | Reward, Giver, Reveal, Handover, RevealCard |
| Notifications | notifications and reminders | Notification, Reminder, Channel |
| Moderation | reports, blocks, upload checks | Report, Block, ContentCheck |
| Billing | payment for our AI judge | Subscriber, the other terms after the money discussion |

Billing is the eighth context and is needed where PLATFORM_AI judges. Who pays, for what and how much is not decided yet, so it has no events or entities for now.

Where the contexts live: Identity is a separate service, the other seven are modules of a single monolith `services/core`. Details in [architecture-map.md](architecture-map.md).

## BC Map

```mermaid
flowchart LR
    Identity -- GuestBecameAccount --> Participation
    Participation -- CounterTermsProposed --> Notifications
    Participation -- ParticipationStarted --> Notifications
    Participation -- ParticipationStarted --> Judging
    Judging -- ProofSubmitted --> Moderation
    Judging -- ProofEscalatedToJudge --> Notifications
    Judging -- RedoRequested --> Notifications
    Judging -- JudgeTimedOut --> Notifications
    Judging -- ProofAccepted --> Participation
    Participation -- AchievementEarned --> Rewards
    Participation -- ParticipationCompleted --> Rewards
    Rewards -- RewardRevealed --> Notifications
    Moderation -- UserBlocked --> Identity
```

Communication rules:

- Contexts talk through events. Directly importing another context is forbidden. Core event classes live in the shared package `shared`.
- `GuestBecameAccount` and `UserBlocked` cross the boundary between the identity and core services, so they go through Redis Streams.
- `ParticipationStarted` carries the judge kind and the proof rules to Judging. Judging stores its own copy.
- One exception: at the moment of consent, Participation requests the current terms from Challenges through its public interface and stores its own copy. After that, changes to the challenge do not affect the active participation.
- The content of a hidden reward lives in Rewards. Challenges holds only a reference to the reward, so the hidden content cannot end up on the challenge page.
- The nudity check on uploads lives in Moderation, which listens to `ProofSubmitted`. Judging does not know about it.
- Challenges sends no events to anyone: the user forwards invitations themselves, and the terms are taken from it by request.

## Structure of each context

| Context | Entities | Structure | Why |
|---|---|---|---|
| Identity | Account, Guest, Session | handler/service/repo | three entities, few rules |
| Challenges | Challenge, Goal, Template, ProofRule | handler/service/repo | mostly storing settings |
| Participation | Participation, Terms, Progress, Achievement | domain/app/infra | the main product rules: consent, immutable terms, skipping without failing; they must be tested without a database or HTTP |
| Judging | Proof, Verdict, Escalation, Appeal | domain/app/infra | the AI model, photo storage and capture check will change; a port in domain gives a stub for tests |
| Rewards | Reward, Reveal, Handover | handler/service/repo | three entities, one use case |
| Notifications | Notification, Reminder | handler/service/repo | listens to events and sends |
| Moderation | Report, Block | handler/service/repo | two entities |
| Billing | not defined yet | handler/service/repo | tentative, to be revisited after the money discussion |

One person changes all contexts together with an agent.

First context: Participation together with a minimal Challenges. The MVP hypothesis ("pairs carry a participation through to the reward handover and start the next one") is tested exactly here. Judging is the simplest at the start: a human judge, one tap, no AI. Then OWN_AI through MCP, then PLATFORM_AI together with Billing.

## Open questions

- How far a guest can go without an account: only view the offer, accept it, or submit proofs.
- What happens after `ParticipationExpired`. In the plan a failed attempt does not close the participation, but nothing is said about the deadline.
- Which context owns `InvitationOpened`.
- The PLATFORM_AI payment model: who pays, for what, what about refunds and purchases through Apple. A separate discussion.
- How much time there is for an appeal. This decides when we delete the photo.

## Technical decisions

The stack, services and boundary checks are described in [architecture-map.md](architecture-map.md), the reasons in [adr/](adr/).
