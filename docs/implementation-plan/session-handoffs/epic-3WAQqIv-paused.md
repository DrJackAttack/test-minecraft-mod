# Epic 3WAQqIv: Playing on the shared server — Session Handoff (Paused)

**Paused:** 2026-12-19
**Reason:** The user asked for a break (token use)

## Progress Snapshot

No TOR is finished to the epic's standard: the full gates, the proof that the tests can fail, and the
self-assessment have not been run. No problem was found in the mod; `src/main` and `src/client` are unchanged.

### TOR IDs Completed
- None yet (see above).

### TOR IDs In Progress
- TOR-04-iXygDk5 — `SameDamageClientGameTest` passed in `runInstalledClientGameTest` (8 damage in both). A log line
  was added to it afterwards; re-run.
- TOR-04-Uo10Qf9 — `ServerRestartClientGameTest` passed in the same run. Not edited since.
- TOR-04-Gs69jYs, TOR-04-FlFoXgz — `TwoPlayersClientGameTest` and `FriendClientGameTest` passed once in
  `runTwoPlayersClientGameTest`. Edited since, not re-run: the friend now waits 20 ticks and checks again before the
  screenshot, because the first one still showed the ore; the friend's own sword is cleared before the swings.
- TOR-04-P71Nw1n — the automated part passed in that same run; re-run it too. `tests/manual/TOR-04-P71Nw1n.md` is not
  written, and the `runSecondClient` run in `build.gradle` has never been started.
- TOR-04-Er1a7tr, TOR-04-H6z1cmz — `ExistingWorldClientGameTest` is written and compiles. It has never been run.

### TOR IDs Not Started
- None.

## Files Created/Modified So Far

In `src/gametest/java/io/github/drjackattack/rubygear/test/`:

| File | State |
|---|---|
| `InstalledServer.java` | Reworked: new, copied, or same world; console commands with answers; join, leave, clean stop |
| `SecondGame.java`, `Signals.java` | New: a friend's game in its own process, and how two games keep in step. Works |
| `Hands.java`, `TestFiles.java` | New: mouse and keyboard actions; copying and deleting folders. Work |
| `TwoPlayersClientGameTest.java`, `FriendClientGameTest.java` | New: see above |
| `SameDamageClientGameTest.java`, `ServerRestartClientGameTest.java` | New: see above |
| `ExistingWorld.java`, `ExistingWorldMaker.java`, `SavedWorld.java` | New: shared steps, the world maker, the world-file reader. Worked with the first, larger settings |
| `ExistingWorldClientGameTest.java` | New, never run |
| `InstalledServerClientGameTest.java`, `StartupClientGameTest.java`, `TestRun.java` | Small edits for the new runs |

Elsewhere: `build.gradle` (new runs, `makeExistingWorld`, `runSecondClient`), `src/gametest/resources/fabric.mod.json`
(test list), `src/gametest/resources/existing-world/` (see the first open question).

## Key Decisions Made So Far

- `develop` moved during the session (docs only: ruby armor, epics 8eYMuov and 1sFsISQ). The branch was
  fast-forwarded to it. Both new epics use this epic's two-player setup, so `SecondGame.start` takes a folder and name.
- The two games signal each other through files; what a player sees still comes only from the server.
- Test classes are loaded in runs without Ruby Gear too, so no static field may use the mod's classes.
- The world maker reopens the world, still without Ruby Gear, until a whole visit changes no block. Water and lava in
  new caves kept flowing (62 blocks on the first visit, 0 on the second) and would have looked like the mod's doing.
- The first world was 324 chunks and 9.1 MB. The approved plan says "a few MB at most", so the view distance went from
  4 to 2 and the tour from 80 to 48 blocks.

## Resume Instructions

When resuming this epic, start by:
1. Reading this handoff file
2. Reading the epic spec: `docs/implementation-plan/phase-3-shared-server/epic-3WAQqIv-playing-on-the-shared-server.md`
3. The next task to work on is: **settle the existing world (first open question), then run
   `./gradlew runExistingWorldClientGameTest` for the first time**
4. Then:
   - Write `existing-world/README.md` (how it was made, seed `ruby friends`, player `Explorer`), and mark the world's
     files as binary in `.gitattributes` before they are first committed.
   - Re-run `runTwoPlayersClientGameTest`, `runInstalledClientGameTest`, and `runMissingModClientGameTest` (not run
     since `InstalledServer` and `build.gradle` changed), and look at the screenshots.
   - Show that the key tests can fail, write the operator checklist, and try `runSecondClient`.
   - Run all gates, and `runInstalledGameTests --max-workers=1` against CI's 30-minute limit. CI's log paths do not
     keep the friend's `game-output.log`.
   - Update `docs/architecture.md` and `CLAUDE.md`, then do the plan's closing steps.

The full plan is in the transcript of session `5174a009-0d6f-4624-be25-fba2d1f5dd6c`.

## Open Questions / Blockers

- **Which world is in `src/gametest/resources/existing-world/`?** At the time of writing it was the first, 9.1 MB
  world, made with the old settings. `./gradlew makeExistingWorld` was still running with the smaller settings and
  replaces it only if it succeeds. Check `build/make.log` and the folder's size; if it is still 9.1 MB, run the task
  again. Do not commit the 9.1 MB world.
- **One unexplained stop.** The first run with the smaller settings ended when the game logged a normal "Stopping!"
  while it waited for the server, with no test error, as if its window had been closed. The cause is not known.
  Investigate if it happens again.
