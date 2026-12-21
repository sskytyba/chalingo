# Chalingo

MVP plan: [MVP plan: a game of goals and rewards](https://claude.ai/artifact/5ysCEE4sC8bkegZxpzBhB2)

A game of goals and rewards for two or more people. The author creates a challenge: sets the goals, what proof closes each of them, who the judge is, and what reward waits at the end. The reward can stay hidden until the finish. The performer gets an invitation by link or QR code, can propose their own terms, and once they agree, the terms are locked and never change. The performer takes proof photos with the camera, and the judge (a person, their own AI, or our paid AI) accepts them or asks for "a bit more". When all goals are closed, the reward is revealed and the giver confirms the handover. MVP hypothesis: couples carry a challenge through to the reward handover and start the next one.

Status: a skeleton without business logic. The first version is described in [SPEC.md](SPEC.md), system boundaries in [docs/bc-map.md](docs/bc-map.md), architecture in [docs/architecture-map.md](docs/architecture-map.md).

## Running

You need JDK 25, Node 22.18+ with corepack, and Docker. The build takes all other tools from the repository.

```sh
cp .env.example .env   # and fill in POSTGRES_PASSWORD
make dev               # Postgres, Redis, core, identity, web, mcp
make down              # stop the containers
make ci                # lint and all tests
```

`make test-ios` needs Xcode and an iPhone simulator: `sudo xcodebuild -runFirstLaunch`, then `xcodebuild -downloadPlatform iOS`.
