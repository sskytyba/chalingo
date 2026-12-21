# Judging

Accepts proofs and takes them to a final verdict: a human, their own AI or our AI, redo, appeal, photo deletion.

Structure: domain/app/infra.

## Terms

- **Proof**: a proof the performer took with the camera
- **JudgeKind**: the kind of judge: HUMAN, OWN_AI or PLATFORM_AI; fixed in Terms
- **Verdict**: the decision on a proof; stores who exactly made it
- **Redo**: a request for "a bit more", that is, another proof
- **Appeal**: the single appeal against a PLATFORM_AI verdict

## Publishes

- `ProofSubmitted`: the performer took a proof
- `ProofEscalatedToJudge`: OWN_AI was unsure and passed it to a human
- `RedoRequested`: the judge asks for another proof
- `ProofAccepted`: the proof is accepted
- `JudgeTimedOut`: the judge is silent; the fallback path kicked in
- `AppealRequested`: a party filed an appeal
- `ProofDeleted`: the photo is deleted after the final verdict

## Listens to

- `ParticipationStarted` from Participation: the judge kind and proof rules; we keep our own copy

Full context map: [docs/bc-map.md](../../../../../../../../../docs/bc-map.md).
