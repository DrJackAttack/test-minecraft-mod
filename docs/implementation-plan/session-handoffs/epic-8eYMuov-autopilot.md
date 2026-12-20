# What autopilot decided — 8eYMuov (ruby-armor) — Ruby armor

Written by autopilot when this epic merged. It holds the questions autopilot asked, the answers it was given or took itself, what it changed without asking, and what its checks left for a person. The build plan and the session handoffs are beside it.

## Summary
- **Merged:** into `develop` at `c92a5e246` on 2026-12-19 22:23, in run 20261219-213032.
- **Runs:** 2.
  - 20261219-212654: skipped — belongs to DrJackAttack; queue it explicitly to take it; TOR-05-F31gzCt is operator-observed: parks for a person before verify.
  - 20261219-213032: merged — verify PASS, merge gate green. Sessions: plan-1 opus, effort high; build-1 sonnet, effort high; audit-1 opus, effort medium; verify-1 opus, effort medium.
- **Cost and time:** $11.48, 51 m of sessions.
- **Plan approved by:** lint, not a person.
- **How careful:** provisional (the AI decided where a full run would have asked) in run 20261219-212654, 20261219-213032; what it decided is under "Decided for you".

## Code changed without asking
Existing tests changed:
- `src/gametest/java/io/github/drjackattack/rubygear/test/FriendClientGameTest.java` — adds checks that the friend sees each worn ruby armor piece with its texture (TOR-05-F31gzCt); existing checks are unchanged
- `src/gametest/java/io/github/drjackattack/rubygear/test/RubyGearAttackDamageClientGameTest.java` — slotOf, slot position and tooltip line lookup move to the InventoryView helper, shared with the armor tooltip test; checks are unchanged
- `src/gametest/java/io/github/drjackattack/rubygear/test/RubyGearNamesAndLooksClientGameTest.java` — inventoryStack and checkOwnTexture move to the InventoryView helper, shared with the armor client tests; checks are unchanged
- `src/gametest/java/io/github/drjackattack/rubygear/test/RubyGearServerGameTest.java` — floor, name, totalLevels, pairs and the 1,000-times enchanting set-up move to the TestArea helper so the armor server tests share one copy; assertions and cites are unchanged
- `src/gametest/java/io/github/drjackattack/rubygear/test/TestPlayer.java` — adds finishLoading, which the armor wear test needs because a server player takes no damage until the game reports it has loaded; existing behaviour is unchanged
- `src/gametest/java/io/github/drjackattack/rubygear/test/TwoPlayersClientGameTest.java` — adds a step where the first player wears each ruby armor piece for the friend to see (TOR-05-F31gzCt); existing steps are unchanged
Each reason is also in `.autopilot/test-changes.jsonl`.

## The look
Not stopped for your look (provisional run): 0 picture(s) of its screens are kept in `look/8eYMuov/`, and it changed the project's instructions file (CLAUDE.md) in Project Overview. See "Decided for you in this provisional run".

## What the checks said
Seen wrong and left as is (said by the final check; each is a known defect in what merged or in what it stands on):
- Server restart test (earlier epic): the build's handoff says `ServerRestartClientGameTest` failed once, then passed on the next run. It may fail again under load.
- Ruby Hoe enchanting check (TOR-03-3CnRvjW, earlier epic): one recorded run was 4.5% below gold, close to the 5% limit, so it could fail by chance.
- Armor enchanting test: it's random, using the sample size and limit its requirement sets. I estimate a false failure about once in 100 runs.

Not proven for real: 2 notes, written into `docs/implementation-plan/status/epic-8eYMuov.md` as `unconfirmed-` lines; the project's status lists them until a person confirms them.

## Evidence
Every session's log, prompt and picture stays in autopilot's workspace while it exists: `C:\Users\schav\projects\test-minecraft-mod.autopilot`, run 20261219-212654, 20261219-213032. Nothing from it is copied here.
