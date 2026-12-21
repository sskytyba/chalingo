# Participation

Runs the participation of one performer: consent, the terms that are fixed after it, progress, achievements. The main product rules live here; we test them without a database or HTTP.

Structure: domain/app/infra.

## Terms

- **Participation**: one performer's participation in a challenge
- **Participant**: only the performer; the judge and the giver are roles, not participants
- **Terms**: the terms fixed at the moment of consent; our own copy
- **Progress**: which goals are already closed
- **Achievement**: the result of completing the whole challenge or part of it

## Publishes

- `CounterTermsProposed`: the performer proposed their own terms
- `ChallengeDeclined`: the performer declined
- `ParticipationStarted`: the terms are accepted and fixed
- `GoalConfirmed`: a goal is closed
- `AchievementEarned`: the challenge or one of its stages is closed
- `ParticipationCompleted`: all goals are closed
- `ParticipationExpired`: the deadline passed with goals not closed

## Listens to

- `GuestBecameAccount` from Identity, via Redis Streams
- `ProofAccepted` from Judging

Full context map: [docs/bc-map.md](../../../../../../../../../docs/bc-map.md).
