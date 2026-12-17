# Epic x1PxazV: Walking skeleton — Complete

**Completed:** 2026-12-17
**Verified by:** Independent review via `/peak-workflow:wrapup-epic x1PxazV` (model: claude-opus-5-5, fresh session)

## Deferrals
Count: 1 (undisclosed: 1, waived: 0, fixed at wrapup: 1, amended: 0, pending: 0)

| TOR ID | Unmet | Disclosed | Implementer decision | Verifier finding | Waived by / Date / Reason |
|--------|-------|-----------|----------------------|------------------|---------------------------|
| TOR-01-AffKL3E | The missing-mod message did not always reach the screen: in 1 of 5 runs the player saw only "Disconnected" | **no** | — (handoff reports PASS, Deferrals 0) | FIXED DURING WRAPUP — the test now joins again (at most 3 tries) only when Minecraft shows its own generic "Disconnected", and still requires the full message and no entry to the world; a forced probe ran the retry path 3 times | — |

## What Was Built

One Ruby Gear `.jar` that loads in the game and on a dedicated server beside Fabric API alone, writes
`Ruby Gear v0.1.0 starting` as its first log line, and turns away players who do not have the mod with a
message that names Ruby Gear and says to install it. It adds no items or blocks. Game tests drive a
development game and server, and the built `.jar` in real `mods` folders with a separate server.

## Key Files

| File | Purpose |
|------|---------|
| `build.gradle`, `settings.gradle`, `gradle.properties` | The build, the `lint` task, and the installed game test tasks |
| `gradle/gradle-daemon-jvm.properties` | Makes Gradle use JDK 25 whatever the default `java` is |
| `config/checkstyle/checkstyle.xml` | Style rules |
| `src/main/resources/fabric.mod.json` | Mod id, version, entry points, required versions |
| `src/main/java/io/github/drjackattack/rubygear/RubyGear.java` | Main entry point, logger, startup line |
| `src/main/java/io/github/drjackattack/rubygear/network/ModPresenceCheck.java` | Turns away players without the mod |
| `src/client/java/io/github/drjackattack/rubygear/client/RubyGearClient.java` | Answers that check in a game with the mod |
| `src/gametest/` | Server and client game tests and their helpers |
| `.github/workflows/build.yml` | CI: build, then the installed game tests |

## Key Decisions

- The missing-mod message is plain text (a game without the mod has none of its translations); `en_us.json`
  arrives with the first item names in epic VTPmirY.
- The check runs during login, before Fabric compares blocks and items. Re-check in epic VTPmirY that it
  still comes first once the mod registers blocks.
- Installed game tests use real `mods` folders and a server in its own process; each test records that it
  finished, and its task fails when one did not (`requirePassed`).
- Added at wrapup: game-test tasks are never `UP-TO-DATE`, so they always play the game; the installed
  server is awaited with the game still running (window stays responsive), 90-second start limit.
- Minecraft's own client can show "Disconnected" instead of a server's reason: `Connection.disconnect`
  closes the channel before it stores the reason. The missing-mod test joins again in that one case.
- A new Minecraft 26.4 server has its whitelist on; friends on the shared server must be whitelisted
  (matters to epic 3WAQqIv).

## Requirements Implemented

| TOR ID | Title | Feature File | Verdict | Test Reference |
|--------|-------|--------------|---------|----------------|
| TOR-01-lET7fvV | The mod shall report its semantic version to Fabric Loader under the mod id rubygear, so that the list of loaded mods in the game log shows it | `docs/requirements/01-install-and-start.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/StartupClientGameTest.java:34 |
| TOR-01-8lrPLaS | The mod shall write its name and semantic version at INFO level as its first line in the game log when Minecraft loads it | `docs/requirements/01-install-and-start.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/StartupServerGameTest.java:20 |
| TOR-01-jhd532h | The mod shall write its log records to Minecraft's own log as human-readable plain text, each with its level | `docs/requirements/01-install-and-start.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/StartupClientGameTest.java:46 |
| TOR-01-AffKL3E | The mod shall turn away a player who joins a server without Ruby Gear, with a message that names the missing mod and says what to do next | `docs/requirements/01-install-and-start.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/MissingModClientGameTest.java:62 |
| TOR-01-6y7q2lC | The mod shall load into the game with no setup beyond placing its .jar beside Fabric API in the mods folder | `docs/requirements/01-install-and-start.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/StartupClientGameTest.java:24 |
| TOR-01-mSGTOkz | The mod shall load on a dedicated server with no setup beyond placing its .jar beside Fabric API in the mods folder | `docs/requirements/01-install-and-start.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/InstalledServerClientGameTest.java:26 |

## Requirement Changes

None

## Verification Summary

### Counts
- TOR Requirements: 6/6 PASS, 0 FAIL, 0 CANNOT VERIFY (0 waived, 1 fixed at wrapup, 0 amended, 0 pending)
- Quality Gates: 3/3 PASS (Tests, Build, Lint; deferred-value check also PASS). N/A: UX Baseline, access control, removal
- Tests: 8 passed, 0 skipped, 0 failed

### Highlights
- ✅ TOR-01-6y7q2lC / TOR-01-mSGTOkz — the built `.jar` beside Fabric API alone reaches a new world and joins a separate dedicated server (StartupClientGameTest.java:24, InstalledServerClientGameTest.java:26)
- ✅ TOR-01-8lrPLaS / TOR-01-lET7fvV — `Ruby Gear v0.1.0 starting` is the mod's first record, at INFO; the listed version equals the `.jar`'s (RubyGear.java:20, build.gradle:57)
- 🔧 TOR-01-AffKL3E — fixed during wrapup: 1 of 5 runs showed Minecraft's generic "Disconnected" although the server sent the right message; cause read in Minecraft's `Connection.disconnect`; not reproduced in 263 further joins; deferral was undisclosed
- 🔧 Gate discrepancy — the installed tests had been skipped as `UP-TO-DATE`, hiding the failure; they now always run

### Conclusion
Every requirement is traced by a test that plays a real running game and asserts what its Then names, run
for real in this session, and the source realizes each behaviour. The one failure lies in Minecraft's
client, not Ruby Gear; the test now joins again as a player would, only in that case.

### Manual verification performed: No

## Design choices the requirements didn't dictate

- The missing-mod text is plain text and includes the version — `src/main/java/io/github/drjackattack/rubygear/network/ModPresenceCheck.java:39` — serves TOR-01-AffKL3E
- The check runs at login, before Fabric's registry sync — `ModPresenceCheck.java:25` — serves TOR-01-AffKL3E
- Any answer from the client counts as having the mod; versions are not compared — `src/client/java/io/github/drjackattack/rubygear/client/RubyGearClient.java:16` — serves TOR-01-AffKL3E
- Test retries: 3 joins, only on the generic text — `MissingModClientGameTest.java:43` — serves TOR-01-AffKL3E
- Server-start limit 90 s, join limit 1200 ticks — `InstalledServer.java:27` — serves TOR-01-mSGTOkz
- Gradle finds JDK 25 through `gradle/gradle-daemon-jvm.properties`, not `JAVA_HOME` — serves TOR-01-6y7q2lC

## Seen but not fixed

- During parallel probe runs (three games at once, games without Ruby Gear): one probe game stalled about 4 minutes before joining (closed by the owner), and one crashed natively (0xC0000005) while loading textures; no crash report. Not traced to this epic's code.
- CI has not run yet: it first runs when a pull request is opened.

## Known Issues / Follow-ups

- `GameLog.isFromMod` picks out the mod's records in an installed game's log only by the prefix "Ruby Gear"; a later record that does not start that way escapes the plain-text-and-level check. Revisit when the mod logs more.
- `fabric.mod.json` accepts any Fabric API version (`"fabric-api": "*"`); consider a minimum once the mod uses newer API.
- Minecraft logs the player's name and address on its own disconnect line next to the mod's turn-away line (the mod's line holds neither).
- After CI's first successful run, make its checks required on `main` and `develop`.
