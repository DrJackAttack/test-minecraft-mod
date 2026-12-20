# What autopilot decided — 1sFsISQ (full-ruby-suit-light) — The full ruby suit's light

Written by autopilot when this epic merged. It holds the questions autopilot asked, the answers it was given or took itself, what it changed without asking, and what its checks left for a person. The build plan and the session handoffs are beside it.

## Summary
- **Merged:** into `develop` at `8fcc59d50` on 2026-12-20 09:38, in run 20261220-091957.
- **Runs:** 3.
  - 20261219-212654: blocked — dependency not merged: 8eYMuov (SKIPPED).
  - 20261219-213032: parked — stopped by the STOP file during verify-1. Sessions: plan-1 opus, effort high; build-1 sonnet, effort high; audit-1 opus, effort medium; verify-1 opus, effort medium.
  - 20261220-091957: merged — verify PASS, merge gate green. Sessions: verify-1 opus, effort medium.
- **Cost and time:** $12.30, 73 m of sessions.
- **Plan approved by:** lint, not a person.
- **How careful:** provisional (the AI decided where a full run would have asked) in run 20261219-212654, 20261219-213032, 20261220-091957; what it decided is under "Decided for you".

## Questions and answers
- `gates/1sFsISQ-1.json` (resume, run 20261219-213032) — 1sFsISQ (full-ruby-suit-light) — The full ruby suit's light stopped: stopped by the STOP file during verify-1. Continue it in the next run?
  - Answer: "Resume from where it stopped", by DrJackAttack, on 2026-12-20.

## Code changed without asking
Run 20261220-091957: Fixed by the final check, checked by itself: src/gametest/java/io/github/drjackattack/rubygear/test/SuitLightLeavesNothingClientGameTest.java. What it asked, answered with its own recommendation: "Seen but not fixed yet: the mushroom case in SuitLightLeavesNothingClientGameTest.java (mushroomStays) can never fail. It says it shows that the suit's light does not uproot a mushroom, but in Minecraft 26.4 a mushroom staying in place does not depend on light, so it would pass with any light. The requirement it sits under (TOR-06-0bM0GDG) is fully checked by the other cases in the same file. Recommendation: Fix now — remove the case and its two helper methods, because a check that cannot fail gives false confidence. How to proceed?" → Fix now; "Seen but not fixed yet: docs/design-notes.md (note 24) says blocks do not react to the suit's light, and docs/playing.md does not mention the exception: in a cold place, falling snow does not settle and water does not freeze close to a wearer, as near glowstone (Minecraft's weather code reads the light). Nothing is changed or left behind, so no requirement is broken. Recommendation: Fix now — one true sentence in each file, no code change. How to proceed?" → Fix now. No separate review ran on these changes.

Existing tests changed:
- `src/gametest/java/io/github/drjackattack/rubygear/test/InstalledServer.java` — adds kill, which the crash case (TOR-06-7T1Pznc) needs to stop a server without warning; existing behaviour is unchanged
- `src/gametest/java/io/github/drjackattack/rubygear/test/SecondGame.java` — start takes which run the other game plays, so that the three-player check (TOR-06-pI2j2hg) can start two more games; the existing caller passes the friend run as before
- `src/gametest/java/io/github/drjackattack/rubygear/test/TestRun.java` — adds the two runs of the three-player check (TOR-06-pI2j2hg); existing runs are unchanged
- `src/gametest/java/io/github/drjackattack/rubygear/test/TwoPlayersClientGameTest.java` — passes the friend run to SecondGame.start, which now takes it; its checks are unchanged
Each reason is also in `.autopilot/test-changes.jsonl`.

## What the checks said
Seen wrong and left as is (said by the final check; each is a known defect in what merged or in what it stands on):
- TOR-05-F31gzCt (another player sees each worn armor piece), from the earlier epic 8eYMuov, is still recorded as not observed by a person. To settle it, run `/peak-workflow:wrapup-epic 8eYMuov reverify TOR-05-F31gzCt`.

Not proven for real: 3 notes, written into `docs/implementation-plan/status/epic-1sFsISQ.md` as `unconfirmed-` lines; the project's status lists them until a person confirms them.

## Evidence
Every session's log, prompt and picture stays in autopilot's workspace while it exists: `C:\Users\schav\projects\test-minecraft-mod.autopilot`, run 20261219-212654, 20261219-213032, 20261220-091957. Nothing from it is copied here.
