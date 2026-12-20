# Epic 8eYMuov: Ruby armor — Reverified 2026-12-20

**Verified by:** `/peak-workflow:wrapup-epic 8eYMuov reverify` (model: Claude Sonnet 5.5). Not a fresh session: the same
conversation had run autopilot for this epic, but wrote none of its code or tests.

| TOR ID | Title | Was | Verdict | Evidence |
|--------|-------|-----|---------|----------|
| TOR-05-F31gzCt | The mod shall show players on a server the ruby armor that other players wear | Verification failed (2026-12-19: NOT OBSERVED) | PASS | operator-observed: "From a second game or a friend on a server, I saw helmet, chestplate, leggings and boots on the other player, each ruby coloured."; tests/manual/TOR-05-F31gzCt.md; src/gametest/java/io/github/drjackattack/rubygear/test/TwoPlayersClientGameTest.java:185; src/main/resources/assets/rubygear/equipment/ruby.json:1 |

Tests gate: PASS on the second run of `./gradlew runInstalledGameTests`; `build` and `runClientGameTest` passed
first time. UX Baseline: N/A — no UI requirement in scope.

The first run of `runInstalledGameTests` failed in `TwoPlayersClientGameTest`, at the ore step before the armor
steps: "The Ruby is gone again" (FriendClientGameTest.java:81, TOR-04-Gs69jYs). The same code passed on the next
run, so the test is intermittent.

Notes accepted as they are by the owner: the server restart test that failed once, the Ruby Hoe enchanting run near
its limit, the armor enchanting test's chance of a false failure, and the CLAUDE.md overview change.
