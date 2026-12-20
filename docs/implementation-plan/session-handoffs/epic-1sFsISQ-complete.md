# Epic 1sFsISQ: The full ruby suit's light — Complete

**Completed:** 2026-12-20
**Verified by:** Independent review via `/peak-workflow:wrapup-epic 1sFsISQ` (model: claude-opus-5-5, fresh session)

## Deferrals
Count: 1 (undisclosed: 0, waived: 0, fixed at wrapup: 1, amended: 0, pending: 0)

| TOR ID | Unmet | Disclosed | Implementer decision | Verifier finding | Waived by / Date / Reason |
|--------|-------|-----------|----------------------|------------------|---------------------------|
| TOR-06-0bM0GDG | — | n/a (redundant) | — | FIXED DURING WRAPUP — redundant: TOR-06-0bM0GDG already covered by `src/gametest/java/io/github/drjackattack/rubygear/test/SuitLightLeavesNothingClientGameTest.java:92`; removed the mushroom case `mushroomStays` of the same file, which could not fail | — |

## What Was Built

A player who wears all four pieces of ruby armor gives off light level 15 that fades like glowstone's. It moves
with them, works underwater, keeps monsters that need darkness from appearing, and is seen by other players. It
changes no blocks and leaves nothing behind, even when the server is killed.

## Key Files

| File | Purpose |
|------|---------|
| `src/main/java/io/github/drjackattack/rubygear/light/` | Who wears the suit, where each light is, and how it spreads |
| `src/main/java/io/github/drjackattack/rubygear/mixin/LightEngineMixin.java` | Adds the light where Minecraft reads light |
| `src/main/java/io/github/drjackattack/rubygear/mixin/BlockStateBaseMixin.java` | Keeps blocks from reacting to the light |
| `src/client/java/io/github/drjackattack/rubygear/client/SuitLightView.java` | Redraws what the light changed |
| `src/gametest/java/io/github/drjackattack/rubygear/test/*SuitLight*` | The tests |

## Key Decisions

- The light is a layer added when light is read, never written into the world's light data (design note 24).
- The server and each player's game work it out by themselves; the mod sends no packet for it.
- Re-check both mixins for every new Minecraft version.

## Requirements Implemented

Test files are under `src/gametest/java/io/github/drjackattack/rubygear/test/`.

| TOR ID | Title | Feature File | Verdict | Test Reference |
|--------|-------|--------------|---------|----------------|
| TOR-06-ilDRbKl | The full ruby suit shall light the area around the player who wears it at light level 15, fading with distance as glowstone's light does | `docs/requirements/06-ruby-suit-light.feature.md` | PASS | RubySuitLightClientGameTest.java:82 |
| TOR-06-jZgZajQ | Ruby armor shall give no light while any of its four pieces is missing | `docs/requirements/06-ruby-suit-light.feature.md` | PASS | RubySuitLightClientGameTest.java:120 |
| TOR-06-PSKCpRm | The full ruby suit's light shall move with the player, leaving the places they have left dark again | `docs/requirements/06-ruby-suit-light.feature.md` | PASS | RubySuitLightClientGameTest.java:152, RubySuitLightServerGameTest.java:98 |
| TOR-06-6eyylCD | The full ruby suit's light shall go out when the player takes any piece off | `docs/requirements/06-ruby-suit-light.feature.md` | PASS | RubySuitLightClientGameTest.java:173 |
| TOR-06-ROFrTkD | The full ruby suit shall keep giving light while the player is underwater | `docs/requirements/06-ruby-suit-light.feature.md` | PASS | RubySuitLightClientGameTest.java:241 |
| TOR-06-9ke6PXw | The full ruby suit's light shall keep hostile mobs that need darkness from appearing in the area it lights | `docs/requirements/06-ruby-suit-light.feature.md` | PASS | RubySuitLightServerGameTest.java:38 |
| TOR-06-0bM0GDG | The full ruby suit's light shall leave nothing behind in the world when it moves on or ends | `docs/requirements/06-ruby-suit-light.feature.md` | PASS | SuitLightLeavesNothingClientGameTest.java:36, RubySuitLightServerGameTest.java:129 |
| TOR-06-7T1Pznc | The full ruby suit's light shall leave nothing behind in the world after the server stops without warning | `docs/requirements/06-ruby-suit-light.feature.md` | PASS | SuitLightAfterCrashClientGameTest.java:31 |
| TOR-06-pI2j2hg | The mod shall show players on a server the light of each full ruby suit that others wear, each suit's light independent of the rest | `docs/requirements/06-ruby-suit-light.feature.md` | PASS | ThreePlayersSuitLightClientGameTest.java:31 |

## Requirement Changes

None

## Verification Summary

### Counts
- TOR Requirements: 9/9 PASS, 0 FAIL, 0 CANNOT VERIFY (0 waived, 0 fixed at wrapup, 0 amended, 0 pending)
- Quality Gates: 4/4 PASS (`lint`; `build`; `runClientGameTest`; `runInstalledGameTests`, all five runs on the first try)
- Tests: 27 server tests passed, 0 failed; the client and installed runs passed (1 test case removed as redundant)

### Highlights
- ✅ TOR-06-ilDRbKl — the light equals a real glowstone's at every spot within 15 blocks, in the game and on the server (RubySuitLightClientGameTest.java:105, light/SuitLight.java:42)
- ✅ TOR-06-7T1Pznc — a real server process is killed after a save; the restarted world has the same blocks and no light (SuitLightAfterCrashClientGameTest.java:31, mixin/LightEngineMixin.java:38)
- ✅ TOR-06-pI2j2hg — three games on one server; the screenshots show two pools of light become one (ThreePlayersSuitLightClientGameTest.java:72, light/SuitLightTracker.java:42)
- 🔧 TOR-06-0bM0GDG — 1 test case removed: Minecraft 26.4's code shows that a mushroom staying in place does not read light, so the case could not fail

### Conclusion
Each requirement is checked in a running Minecraft by a test that follows its Given/When/Then, and the code was read
to confirm how it is met. The full test command passed in this session. No person has looked at it in play yet.

### Manual verification performed: No

## Code Review Findings

- FIXED DURING WRAPUP — `docs/design-notes.md` (note 24) and `docs/playing.md` now say that falling snow does not
  settle and water does not freeze close to a wearer, as near glowstone.
- Security Baseline: no user input reaches a shell, no secrets, nothing personal logged.

## Design choices the requirements didn't dictate

- Blocks' random ticks and survival checks do not see the light, so crops do not grow by it — `mixin/BlockStateBaseMixin.java:21` — serves TOR-06-0bM0GDG
- Weather does see it: no snow settles and no water freezes close to a wearer — `mixin/LightEngineMixin.java:38` — serves TOR-06-ilDRbKl
- Spectators and dead players give no light — `light/SuitLightTracker.java:33` — serves TOR-06-0bM0GDG
- The light sits at the block of the wearer's feet, whatever that block is — `light/SuitLightTracker.java:51` — serves TOR-06-ilDRbKl
- A light that met a chunk that was not loaded is spread again every 10 ticks — `light/SuitLights.java:19` — serves TOR-06-ilDRbKl
- Wearers in the same block share one light, and overlapping lights give the highest level, not a sum — `light/SuitLights.java:96` — serves TOR-06-pI2j2hg
- Server and game each work the light out from the armor worn; no packet carries it — `client/SuitLightView.java:17` — serves TOR-06-pI2j2hg

## Seen but not fixed

- None

## Not proven for real

- In-game check by hand: checked by client game tests and their screenshots. To do it: `./gradlew runClient`.
- Multiplayer by hand: checked by the three-player run. To do it: `./gradlew runServer`, `./gradlew runClient`, and
  `./gradlew runSecondClient`.
- GitHub Actions with three games and a server at once: checked by local runs only. It runs on a push or pull request.

## Known Issues / Follow-ups

- A mod that replaces the game's renderer and reads raw light data may not draw the light (design note 24).
- Both mixins need a re-check for every new Minecraft version.
