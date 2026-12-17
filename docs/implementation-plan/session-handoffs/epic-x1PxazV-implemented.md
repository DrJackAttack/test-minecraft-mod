# Epic x1PxazV: Walking skeleton — implemented

**Date:** 2026-12-17
**Branch:** feature/epic-x1PxazV-walking-skeleton

## What Was Built

A Gradle build that produces one Ruby Gear `.jar`. It loads in the game and on a dedicated server, writes
`Ruby Gear v0.1.0 starting` to the game log, and turns away players who do not have the mod, with a
message that says to install it. It adds no items or blocks.

## Deferrals

Count: 0

None

## Key Files

| File | Purpose |
|---|---|
| `build.gradle`, `settings.gradle`, `gradle.properties` | The build, the `lint` task, and the installed game test tasks |
| `gradlew`, `gradlew.bat`, `gradle/` | Gradle wrapper, and the setting that makes Gradle use JDK 25 |
| `config/checkstyle/checkstyle.xml` | Style rules |
| `src/main/resources/fabric.mod.json` | Mod id, version, entry points, required versions |
| `src/main/java/io/github/drjackattack/rubygear/RubyGear.java` | Main entry point, logger, startup line |
| `src/main/java/io/github/drjackattack/rubygear/network/ModPresenceCheck.java` | Turns away players without the mod |
| `src/client/java/io/github/drjackattack/rubygear/client/RubyGearClient.java` | Answers that check in a game with the mod |
| `src/gametest/` | Game tests and their helpers |
| `.github/workflows/build.yml` | CI |
| `CLAUDE.md`, `README.md`, `CHANGELOG.md`, `docs/architecture.md`, `docs/design-notes.md` | Updated to match |

## Spec Deviations

| TOR ID | As-Written | As-Implemented | Reason |
|---|---|---|---|

No TOR deviates.

## Key Decisions

- **`en_us.json` is left out**, though the spec's Key Components list it. A player without the mod would
  not have that file, so the missing-mod message is plain text. The ore epic adds the file with the first
  item names.
- **The check runs during login**, before Fabric compares blocks and items, so its message should still
  come first once the mod adds blocks. Check that again in the ore epic.
- **Installed game tests.** Fabric's client test shares one process with its server, so it cannot show a
  player who lacks the mod. `runInstalledGameTests` uses real `mods` folders and a separate server.
- **The client game test module is added separately.** Fabric API's released `.jar` does not contain it.
  Without it the game opens normally and the task succeeds with no test run. So each test records that it
  passed, and the task fails if a required test is missing (`requirePassed` in `build.gradle`).
- **A new Minecraft 26.4 server has its whitelist on.** The test server turns it off. Friends joining the
  shared server must be whitelisted; this matters to epic 3WAQqIv.
- **An installed game's log has no logger names**; the development log has them. `GameLog` reads both.
- **Minecraft EULA:** the owner accepted it for the test servers when approving the plan.

## TOR Coverage (self-assessment)

This is the implementer's own assessment. `/peak-workflow:wrapup-epic` verifies each TOR independently.
Test files are in `src/gametest/java/io/github/drjackattack/rubygear/test/`.

| TOR ID | Verdict | Tests | Implementation |
|---|---|---|---|
| TOR-01-lET7fvV | PASS | `StartupServerGameTest`, `StartupClientGameTest`, `InstalledServerClientGameTest` | `fabric.mod.json`, `build.gradle` (`processResources`) |
| TOR-01-8lrPLaS | PASS | `StartupServerGameTest`, `StartupClientGameTest` | `RubyGear.onInitialize` |
| TOR-01-jhd532h | PASS | `StartupServerGameTest`, `StartupClientGameTest`, `MissingModClientGameTest` | `RubyGear.LOGGER` |
| TOR-01-AffKL3E | PASS | `MissingModClientGameTest` | `ModPresenceCheck`, `RubyGearClient` |
| TOR-01-6y7q2lC | PASS | `StartupClientGameTest`, in the development game and the installed game | `fabric.mod.json`, entry points |
| TOR-01-mSGTOkz | PASS | `InstalledServerClientGameTest` | `fabric.mod.json`, `RubyGear`, `ModPresenceCheck` |

## Verification Results (self-assessment)

| Gate | Result |
|---|---|
| `./gradlew lint` | PASS |
| `./gradlew build` (with the server game tests) | PASS |
| `./gradlew runClientGameTest` | PASS |
| `./gradlew runInstalledGameTests` | PASS; also seen to fail when a required test does not run |
| Screenshots: title screen, new world, joined server, missing-mod message | PASS; the title screen picture was taken while the menu was still fading in |
| `./gradlew runServer` | PASS: startup line seen, finished starting, stopped with `stop` |
| `./gradlew runClient` | PASS: startup line seen, resources loaded; then its process was stopped |
| CI (GitHub Actions) | CANNOT VERIFY: it first runs when the branch is pushed and a pull request is opened |
