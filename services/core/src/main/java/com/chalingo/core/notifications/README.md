# Notifications

Listens to events from other contexts and sends notifications and reminders. Has no game rules of its own.

Structure: handler/service/repo.

## Terms

- **Notification**: a notification about an event
- **Reminder**: a reminder, for example to a judge who is silent
- **Channel**: the channel we send through

## Publishes

- `ReminderSent`: a reminder was sent

## Listens to

- `CounterTermsProposed` from Participation
- `ParticipationStarted` from Participation
- `ProofEscalatedToJudge` from Judging
- `RedoRequested` from Judging
- `JudgeTimedOut` from Judging
- `RewardRevealed` from Rewards

Full context map: [docs/bc-map.md](../../../../../../../../../docs/bc-map.md).
