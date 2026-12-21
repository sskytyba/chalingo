# Identity

Accounts, guests and sign-in. A separate service with its own database: it issues OAuth tokens for web, iOS and MCP clients.

Structure: handler/service/repo.

## Terms

- **Account**: an account: email, sign-in method, language
- **Guest**: a person with an invitation token but no account yet
- **UserId**: the single identifier shared by all contexts; `sub` in the token
- **Session**: a sign-in session

## Publishes

- `AccountRegistered`: a user created an account
- `GuestBecameAccount`: a guest created an account; goes to Participation via Redis Streams

## Listens to

- `UserBlocked` from Moderation, via Redis Streams

Full context map: [docs/bc-map.md](../../docs/bc-map.md).
