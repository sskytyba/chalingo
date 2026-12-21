# Moderation

Accepts reports, blocks users and checks uploads for nudity. Judging does not know about this check.

Structure: handler/service/repo.

## Terms

- **Report**: a report on a proof or a user
- **Block**: a user block
- **ContentCheck**: a check of an uploaded photo

## Publishes

- `ContentReported`: a report on a proof or a user
- `UserBlocked`: a user is blocked; goes to Identity via Redis Streams

## Listens to

- `ProofSubmitted` from Judging

Full context map: [docs/bc-map.md](../../../../../../../../../docs/bc-map.md).
