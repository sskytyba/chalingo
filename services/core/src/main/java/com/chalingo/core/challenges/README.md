# Challenges

Stores everything the author set up: goals, the proof rule, the judge, the reward link, templates. The content of the hidden reward is not here; it lives only in Rewards.

Structure: handler/service/repo and a public `api`.

## Terms

- **Challenge**: a facade over all the settings for what the user wants done, by themselves or by others
- **Goal**: one of the tasks of a challenge
- **Author**: who created the challenge
- **Template**: a challenge template; "wish", "dare", "quest" are template names, not model concepts
- **ProofRule**: the rule for which proof closes a goal

## Publishes

No listener handles these events yet:

- `ChallengeCreated`: the author set the goals, proof, judge, reward
- `SampleProofAdded`: the author added a sample proof
- `InvitationSent`: the author sent a link or showed a QR code

## Listens to

Nothing. Participation itself asks for the terms through the `api` package at the moment of consent.

Full context map: [docs/bc-map.md](../../../../../../../../../docs/bc-map.md).
