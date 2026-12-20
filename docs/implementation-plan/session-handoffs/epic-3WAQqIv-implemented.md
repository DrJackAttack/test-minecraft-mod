# Epic 3WAQqIv: Playing on the shared server — Session Handoff (Implemented)

**Implemented:** 2026-12-19

## What Was Built

Tests that play real games on real servers and show that ruby gear works for friends together as it does alone,
that nothing is lost over a server restart, and that adding the mod to an existing world changes only chunks
generated afterwards. No problem was found in the mod: `src/main` and `src/client` are unchanged.

## Deferrals

Count: 0

None

## Key Files

| File | What |
|---|---|
| `src/gametest/java/.../TwoPlayersClientGameTest.java`, `FriendClientGameTest.java` | Two games on one server: mining, giving a sword, swinging gear |
| `src/gametest/java/.../SameDamageClientGameTest.java` | One hit in single-player and on a server |
| `src/gametest/java/.../ServerRestartClientGameTest.java` | Sword, chest, and ore over a restart |
| `src/gametest/java/.../ExistingWorldClientGameTest.java`, `ExistingWorldMaker.java`, `ExistingWorld.java`, `SavedWorld.java` | Adding the mod to a saved world; the world's maker and file reader |
| `src/gametest/java/.../InstalledServer.java`, `SecondGame.java`, `Signals.java`, `Hands.java`, `TestFiles.java` | Test helpers: server, second player's game, mouse and keyboard |
| `src/gametest/resources/existing-world/` | A world made without Ruby Gear, with a README; its files are binary in `.gitattributes` |
| `tests/manual/TOR-04-P71Nw1n.md` | Operator checklist, not yet observed |
| `build.gradle` | New runs `runTwoPlayersClientGameTest` and `runExistingWorldClientGameTest`, `makeExistingWorld`, `runSecondClient` |
| `.github/workflows/build.yml` | Also keeps the friend's `game-output.log` |
| `docs/architecture.md`, `CLAUDE.md` | The new runs and commands |

## Spec Deviations

| TOR ID | As-Written | As-Implemented | Reason |
|--------|------------|----------------|--------|

## Key Decisions

- **Two players:** the first game starts the friend's game itself (`SecondGame.start` takes a folder and a name),
  so one Gradle worker is enough. Epics 8eYMuov and 1sFsISQ are planned to use the same setup.
- The two games signal each other through files; what a player sees still comes only from the server.
- **No villages in the tests' flat worlds.** `InstalledServer.start` turns structure generation off. With it on,
  the players could spawn inside a village, and a house or a villager could block the crosshair: the two-player
  test timed out that way once in this session.
- Test classes also load in runs without Ruby Gear, so no static field in `src/gametest` may use the mod's classes.
- The world maker comes back, still without Ruby Gear, until a whole visit changes no block, because water and
  lava in new caves go on flowing.
- The committed world is 6.2 MB on disk (about 2.7 MB compressed). Remake it for a new Minecraft version.

## TOR Coverage (self-assessment)

Paths are in `src/gametest/java/io/github/drjackattack/rubygear/test/`.

| TOR ID | Verdict | Test | What realizes it |
|---|---|---|---|
| TOR-04-Gs69jYs | PASS | `TwoPlayersClientGameTest.java:69`, `FriendClientGameTest.java:58` | The game, with `data/rubygear/loot_table/blocks/ruby_ore.json` |
| TOR-04-FlFoXgz | PASS | `TwoPlayersClientGameTest.java:84`, `FriendClientGameTest.java:83` | The game's own saving of item data; `registry/RubyItems.java:36` |
| TOR-04-P71Nw1n | PASS (operator-observed pending) | `TwoPlayersClientGameTest.java:160`, `FriendClientGameTest.java:108` | `registry/RubyItems.java:41`; checklist `tests/manual/TOR-04-P71Nw1n.md` |
| TOR-04-iXygDk5 | PASS | `SameDamageClientGameTest.java:27` | `registry/RubyItems.java:36` |
| TOR-04-Uo10Qf9 | PASS | `ServerRestartClientGameTest.java:25` | The game's own world saving |
| TOR-04-Er1a7tr | PASS | `ExistingWorldClientGameTest.java:56` | `registry/RubyWorldGen.java:24` adds ore only when a chunk is generated |
| TOR-04-H6z1cmz | PASS | `ExistingWorldClientGameTest.java:80` | `registry/RubyWorldGen.java:24` |

## Verification Results (self-assessment)

| Check | Result |
|---|---|
| `./gradlew lint` | PASS |
| `./gradlew build` (18 server game tests) | PASS |
| `./gradlew runClientGameTest` | PASS |
| `runExistingWorldClientGameTest` | PASS: 144 explored chunks unchanged; over 1,000 new chunks hold ruby ore |
| `runInstalledClientGameTest`, `runMissingModClientGameTest`, `runTwoPlayersClientGameTest` | PASS (run again after the village fix; one hit does 8.0 in both) |
| Tests can fail | PASS: a changed block, a sword worn between drop and pickup, and armour on the server's target each failed their test |
| `runServer` with `runClient` and `runSecondClient` | PASS for joining: both games joined, no Ruby Gear warnings. Run from a copy of the project (same mod code), so `run/` was not touched. Nothing was judged by eye: that is the TOR-04-P71Nw1n checklist |
| CI time limit | CANNOT VERIFY until pushed. Today's two installed runs take 2 min 15 s in CI, no slower than here; all four took about 6 minutes here, against a limit of 30 |
