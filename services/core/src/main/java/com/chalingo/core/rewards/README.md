# Rewards

The only place where the content of the hidden reward lives. Reveals it and records the handover. Before the reveal, no API gives the content to the performer.

Structure: handler/service/repo.

## Terms

- **Reward**: a reward and its content
- **Giver**: who hands over the reward
- **Reveal**: revealing the reward to the performer
- **Handover**: a handover confirmed by the giver
- **RevealCard**: a reveal card that can be shared

## Publishes

- `RewardRevealed`: the reward is revealed
- `RewardHandedOver`: the giver confirmed the handover
- `RevealCardShared`: the card was shared to stories

## Listens to

- `AchievementEarned` from Participation
- `ParticipationCompleted` from Participation

Full context map: [docs/bc-map.md](../../../../../../../../../docs/bc-map.md).
