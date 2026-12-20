# Epic 3WAQqIv: Playing on the shared server — Complete

**Completed:** 2026-12-19
**Verified by:** Independent review via `/peak-workflow:wrapup-epic 3WAQqIv` (model: claude-sonnet-5-5 and claude-opus-5-5, the session switched models; fresh session)

## Deferrals
Count: 0 (undisclosed: 0, waived: 0, fixed at wrapup: 0, amended: 0, pending: 0)

None

## What Was Built

Ruby gear is shown to work for friends on a server as it does alone: they see each other mine ruby ore and swing
ruby gear, a given sword keeps its enchantments and wear, and nothing is lost over a server restart. Adding the mod
to an existing world changes nothing already explored, and newly explored areas contain ruby ore. The mod's own
code is unchanged; the epic adds tests and the tools they need.

## Key Files

| File | Purpose |
|------|---------|
| `src/gametest/java/.../TwoPlayersClientGameTest.java`, `FriendClientGameTest.java` | Two games on one server |
| `src/gametest/java/.../SameDamageClientGameTest.java`, `ServerRestartClientGameTest.java` | Damage, and restart and rejoin |
| `src/gametest/java/.../ExistingWorldClientGameTest.java`, `SavedWorld.java` | Adding the mod to a saved world |
| `src/gametest/resources/existing-world/` | A world made without Ruby Gear |
| `tests/manual/TOR-04-P71Nw1n.md` | Operator checklist, observed 2026-12-19 |
| `build.gradle` | New test runs, `makeExistingWorld`, `runSecondClient` |

## Key Decisions

- The first test game starts the friend's game itself, so one Gradle worker is enough.
- The two games signal each other through files; what a player sees still comes only from the server.
- The tests' flat worlds generate no villages, which could block a test's view.
- Test classes also load without Ruby Gear, so no static field in `src/gametest` may use the mod's classes.
- The saved world is about 6 MB; remake it for a new Minecraft version.

## Requirements Implemented

| TOR ID | Title | Feature File | Verdict | Test Reference |
|--------|-------|--------------|---------|----------------|
| TOR-04-Gs69jYs | The mod shall show every nearby player on a server when another player mines ruby ore and what it drops | `docs/requirements/04-shared-server.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/FriendClientGameTest.java:58 |
| TOR-04-FlFoXgz | Ruby gear shall keep its enchantments and wear when one player gives it to another | `docs/requirements/04-shared-server.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/TwoPlayersClientGameTest.java:84 |
| TOR-04-P71Nw1n | The mod shall show players on a server the ruby gear that other players hold and swing | `docs/requirements/04-shared-server.feature.md` | PASS | tests/manual/TOR-04-P71Nw1n.md |
| TOR-04-iXygDk5 | Ruby gear shall do the same damage on a server as in single-player | `docs/requirements/04-shared-server.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/SameDamageClientGameTest.java:21 |
| TOR-04-Uo10Qf9 | The mod shall keep ruby items and blocks when a server is restarted and its players rejoin | `docs/requirements/04-shared-server.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/ServerRestartClientGameTest.java:18 |
| TOR-04-Er1a7tr | The mod shall leave everything already in an existing world unchanged when it is added | `docs/requirements/04-shared-server.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/ExistingWorldClientGameTest.java:56 |
| TOR-04-H6z1cmz | The mod shall generate ruby ore in the parts of an existing world that are explored after it is added | `docs/requirements/04-shared-server.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/ExistingWorldClientGameTest.java:80 |

## Requirement Changes

None

## Verification Summary

### Counts
- TOR Requirements: 7/7 PASS, 0 FAIL, 0 CANNOT VERIFY (0 waived, 0 fixed at wrapup, 0 amended, 0 pending)
- Quality Gates: 4/4 PASS (screen-design, access-control and removal gates do not apply)
- Tests: 18 server game tests plus the client and installed-jar tests passed, 0 skipped, 0 failed

### Highlights
- ✅ TOR-04-P71Nw1n — operator-observed: "each of the five tools in the other player's hand, in ruby colour, moving with the swing"
- ✅ TOR-04-Er1a7tr — 144 explored chunks had no block changed; chest and player items identical
- ✅ TOR-04-H6z1cmz — 1,136 new chunks held 14,651 ruby ore blocks
- ✅ TOR-04-iXygDk5 — one sword hit did 8.0 damage in single-player and on a server

### Conclusion
Each requirement has a test that runs a real game, mostly with the built `.jar` on a separate server, and all passed
in this session. `src/main` and `src/client` are unchanged.

### Manual verification performed: No

## Design choices the requirements didn't dictate

Paths are in `src/gametest/java/io/github/drjackattack/rubygear/test/`.

- Test servers with flat worlds generate no villages — `InstalledServer.java:50` — serves every server test
- "Full strength" means waiting 40 ticks and a full attack meter — `Hands.java:55` — serves TOR-04-iXygDk5
- "Unchanged" compares blocks in fully generated chunks, not entities — `ExistingWorld.java:111` — serves TOR-04-Er1a7tr
- The saved world was made with growth, fire, weather and mobs off — `ExistingWorldMaker.java:91` — serves TOR-04-Er1a7tr
- New chunks (at least 1,000) are generated 200 chunks from the centre — `ExistingWorldClientGameTest.java:25` — serves TOR-04-H6z1cmz
- The two games wait up to 120 seconds for each other — `Signals.java:18` — serves TOR-04-Gs69jYs, TOR-04-FlFoXgz, TOR-04-P71Nw1n

## Seen but not fixed

None

## Known Issues / Follow-ups

- Whether GitHub's build fits its 30-minute limit with the new two-game runs is unproven until the branch is pushed.
