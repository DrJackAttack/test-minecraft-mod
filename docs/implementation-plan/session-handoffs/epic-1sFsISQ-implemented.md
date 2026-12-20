# Epic 1sFsISQ: The full ruby suit's light — implementation handoff

## What Was Built

A player wearing all four pieces of ruby armor gives off light level 15 that fades like glowstone's, moves with
them, works underwater, stops mobs that need darkness, and is seen by other players. The light is a layer of its
own, added where light is read, so it is never written into the world.

## Deferrals

Count: 0
None

## Key Files

| File | Change |
|---|---|
| `src/main/java/io/github/drjackattack/rubygear/light/` | New: `SuitLight`, `SuitLights`, `SuitLit`, `SuitLightTracker` |
| `src/main/java/io/github/drjackattack/rubygear/mixin/`, `src/main/resources/rubygear.mixins.json` | New: the mod's first mixins |
| `src/client/java/io/github/drjackattack/rubygear/client/SuitLightView.java` | New: redraws what the light changed |
| `RubyGear.java`, `RubyGearClient.java`, `src/main/resources/fabric.mod.json` | Register the light and list the mixins |
| `src/gametest/.../test/*SuitLight*`, `SuitFriendClientGameTest`, `DarkCave` | New tests and helper |
| `InstalledServer`, `SecondGame`, `TestRun`, `TwoPlayersClientGameTest`, test `fabric.mod.json` | `kill`; `start` takes the run; two new runs; test list. Reasons in `.autopilot/test-changes.jsonl` |
| `build.gradle` | The crash test in the installed run; new `runThreePlayersClientGameTest`, ordered after the two-player run |
| `README.md`, `docs/playing.md`, `CHANGELOG.md`, `docs/architecture.md`, `docs/design-notes.md` | Updated. `docs/installing.md` checked: nothing in it became untrue |

## Spec Deviations

| TOR ID | As-Written | As-Implemented | Reason |
|---|---|---|---|

None.

## Key Decisions

- The light is added at `LightEngine.getLightValue` and computed by each side from the armor worn. Neither of the
  spec's two candidates is used as described (design note 24).
- The trial passed first: underwater (TOR-06-ROFrTkD) and killed server (TOR-06-7T1Pznc).
- Blocks do not react to the suit's light (`randomTick`, `canSurvive`): no melting, growing, or spreading.
- Spectators and dead players give no light.
- The light sits at the wearer's block position and spreads as from glowstone there.
- Known limit: a renderer-replacing mod that reads raw light data may not draw the light.
- Re-check both mixins for every new Minecraft version.
- Beyond the plan:
  - Two server tests: a light left behind when one wearer steps into another's block (a fault found and fixed
    during this session's own review), and the light ending when a wearer leaves a server that keeps running.
  - The plan's mushroom case is in place but cannot fail: 26.4 mushrooms have no light check for staying put.
    The plan's note that glowstone uproots them does not hold for 26.4.
  - The three-player run does not run beside the two-player run, to lower peak memory.

## TOR Coverage (self-assessment)

This is the implementer's own assessment. Tests are under `src/gametest/java/io/github/drjackattack/rubygear/test/`,
code under `src/main/java/io/github/drjackattack/rubygear/`.

| TOR ID | Verdict | Test | Implementation |
|---|---|---|---|
| TOR-06-ilDRbKl | PASS | `RubySuitLightClientGameTest.fourthPieceLightsLikeGlowstone` | `light/SuitLight.java:42`, `mixin/LightEngineMixin.java:38` |
| TOR-06-jZgZajQ | PASS | `RubySuitLightClientGameTest.threePiecesGiveNoLight` | `light/SuitLightTracker.java:33` |
| TOR-06-PSKCpRm | PASS | `RubySuitLightClientGameTest.lightMovesWithThePlayer`, `RubySuitLightServerGameTest` | `light/SuitLights.java:115` |
| TOR-06-6eyylCD | PASS | `RubySuitLightClientGameTest.takingAPieceOffEndsTheLight` | `light/SuitLightTracker.java:33` |
| TOR-06-ROFrTkD | PASS | `RubySuitLightClientGameTest.keepsShiningUnderwater` | `light/SuitLight.java:42` |
| TOR-06-9ke6PXw | PASS | `RubySuitLightServerGameTest.fullSuitKeepsZombiesFromSpawning` | `mixin/LightEngineMixin.java:38` |
| TOR-06-0bM0GDG | PASS | `SuitLightLeavesNothingClientGameTest`, `RubySuitLightServerGameTest` | `light/SuitLights.java:70`, `mixin/BlockStateBaseMixin.java` |
| TOR-06-7T1Pznc | PASS | `SuitLightAfterCrashClientGameTest` | `mixin/LightEngineMixin.java` (raw data untouched) |
| TOR-06-pI2j2hg | PASS | `ThreePlayersSuitLightClientGameTest`, `SuitFriendClientGameTest` | `client/SuitLightView.java`, `light/SuitLightTracker.java:42` |

## Verification Results (self-assessment)

| Gate | Result |
|---|---|
| `./gradlew lint` | PASS |
| `./gradlew build` (27 server tests) | PASS |
| `./gradlew runClientGameTest` | PASS |
| `./gradlew runInstalledGameTests` (all five runs) | PASS, two of the runs only on a second try (below) |
| Screenshots | Looked at: dark with three pieces and lit with four; with three players, one pool of light is left after the piece comes off |
| Console errors | No error from the mod in the runs read |
| In-game check by hand (`./gradlew runClient`) | CANNOT VERIFY: no person at the computer |

**The first full run** (`--max-workers=3`, several games at once) had two failures outside the mod's code:

- `runInstalledClientGameTest`: a game froze at startup in Fabric's client game test framework, before any test
  began, with no Ruby Gear code on any thread. I stopped its process.
- `runMissingModClientGameTest`: the game, which has no Ruby Gear installed in this run, crashed natively
  (exit 0xC0000005).

Both passed when rerun one at a time. Design notes already record a stall and a native crash under parallel runs.

## Not proven for real

- In-game check by hand: checked by client game tests and their screenshots instead. To do it: `./gradlew runClient`.
- Multiplayer by hand: checked by the three-player run instead. To do it: `./gradlew runServer`, `./gradlew runClient`,
  and `./gradlew runSecondClient`.
- GitHub Actions, including whether three games and a server fit its memory and 30-minute limit: checked by local
  runs only. It runs when the branch is pushed or a pull request is opened.
