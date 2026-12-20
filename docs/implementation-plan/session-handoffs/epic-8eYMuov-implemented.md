# Epic 8eYMuov: Ruby armor — implemented

## What Was Built

The Ruby Helmet, Chestplate, Leggings, and Boots: netherite's protection, gold's enchanting, diamond's durability,
repaired with rubies, burned by lava, and open to armor trims, with their own names, inventory and worn textures,
and creative menu places. They give no light; that is Epic 1sFsISQ.

## Deferrals

Count: 0
None

## Key Files

| File | What it is |
|---|---|
| `src/main/java/io/github/drjackattack/rubygear/registry/RubyItems.java` | The armor material, repair tag, equipment asset, four items, creative menu places |
| `src/main/resources/data/rubygear/recipe/`, `advancement/recipes/combat/` | Four recipes and their unlocks |
| `src/main/resources/data/minecraft/tags/item/{head,chest,leg,foot}_armor.json` | The game's armor tags, which feed trims and enchanting |
| `src/main/resources/data/rubygear/tags/item/repairs_ruby_armor.json` | What repairs ruby armor |
| `src/main/resources/assets/rubygear/` | Names, item models (plain and 11 trim materials), equipment asset, textures |
| `src/gametest/.../RubyArmorServerGameTest.java` | Crafting, unlocks, enchanting, wear, repair, lava |
| `src/gametest/.../RubyArmor*ClientGameTest.java` | Protection, tooltips, names and looks, trims, creative menu |
| `src/gametest/.../TwoPlayersClientGameTest.java`, `FriendClientGameTest.java` | The friend's game sees each worn piece |
| `src/gametest/.../TestArea.java`, `InventoryView.java`, `WornLooks.java` | New shared helpers |
| `tests/manual/TOR-05-F31gzCt.md` | Two-player checklist, not yet performed |
| `README.md`, `docs/playing.md`, `CHANGELOG.md`, `CLAUDE.md`, `docs/architecture.md`, `docs/design-notes.md` | Documents (`docs/installing.md` was checked and needed no change) |

## Spec Deviations

| TOR ID | As-Written | As-Implemented | Reason |
|---|---|---|---|

## Key Decisions

- Item ids, permanent: `rubygear:ruby_helmet`, `rubygear:ruby_chestplate`, `rubygear:ruby_leggings`,
  `rubygear:ruby_boots`. Epic 1sFsISQ needs these four.
- One `ArmorMaterial` (`RubyItems.RUBY_ARMOR_MATERIAL`), with values read from the game's materials.
- Armor repair has its own tag, `rubygear:repairs_ruby_armor`.
- Worn looks are checked by counting screenshot pixels by hue. The game keeps view settings (front view, hidden
  HUD) from one client test to the next, so a test that changes them calls `WornLooks.showNormal`.
- Existing test changes are listed with reasons in `.autopilot/test-changes.jsonl`. They move shared helpers out
  and add the armor steps; no existing assertion changed.

## TOR Coverage (self-assessment)

This is the implementer's own assessment.

| TOR ID | Verdict | Test | Implementation |
|---|---|---|---|
| TOR-05-99otP9O | PASS | `RubyArmorServerGameTest.java:70` | `data/rubygear/recipe/ruby_*.json` |
| TOR-05-gpmGIdw | PASS | `RubyArmorServerGameTest.java:119` | `data/rubygear/advancement/recipes/combat/` |
| TOR-05-GxMzsbN | PASS | `RubyArmorProtectionClientGameTest.java:17` | `RubyItems.java:70` |
| TOR-05-aPyLOtu | PASS | `RubyArmorProtectionValuesClientGameTest.java:28` | `RubyItems.java:70` |
| TOR-05-DEwkqvP | PASS | `RubyArmorServerGameTest.java:156` | `RubyItems.java:70`, armor tags |
| TOR-05-EISCf7w | PASS | `RubyArmorServerGameTest.java:179` | `RubyItems.java:70` |
| TOR-05-VOaFAX2 | PASS | `RubyArmorServerGameTest.java:204` | `data/rubygear/tags/item/repairs_ruby_armor.json` |
| TOR-05-5dYbbdf | PASS | `RubyArmorServerGameTest.java:243` | `RubyItems.java:75-78` (not fire resistant) |
| TOR-05-Ib7KvMZ | PASS | `RubyArmorNamesAndLooksClientGameTest.java:26` | `assets/rubygear/` |
| TOR-05-ee0SfIe | PASS | `RubyArmorTrimClientGameTest.java:32` | armor tags, `assets/rubygear/items/` |
| TOR-05-J2X7MMN | PASS | `RubyArmorCreativeMenuClientGameTest.java:26` | `RubyItems.java:95-98` |
| TOR-05-F31gzCt | PASS (operator-observed pending) | `TwoPlayersClientGameTest.java:185`, `FriendClientGameTest.java:135` | `assets/rubygear/equipment/ruby.json` |

## Verification Results (self-assessment)

| Gate | Result |
|---|---|
| `./gradlew lint` | PASS |
| `./gradlew build` (24 server game tests) | PASS |
| `./gradlew runClientGameTest` | PASS |
| `./gradlew runInstalledGameTests --max-workers=3` | PASS on the second run; see below |
| `rubygear` warnings or errors in the game logs | PASS (none) |
| `./gradlew runClient` reaches the title screen | PASS |

- The first installed run had two failures. The armor check in the friend's game counted the spinning Ruby on
  the ground, which was a fault in the new check and is fixed. The existing `ServerRestartClientGameTest` (line 50)
  did not find the ore it had just placed; it passed on the next run with no change to it. The command likely
  reaches the server before the placement does, so it can recur under load.
- The existing Ruby Hoe enchanting check (TOR-03-3CnRvjW) averaged 3 to 5% below the golden hoe in this
  session, close to its 5% limit.
- Screenshots looked at: inventory, each piece worn, each trimmed, tooltips, smithing table, and each piece on
  the other player. The creative menu screenshot shows its first tab only; the test reads every tab's contents.
  The baby-sized worn texture was looked at on a baby zombie with a temporary test that was then removed.

## Not proven for real

- TOR-05-F31gzCt, a person watching another player: checked instead by the friend's game in
  `runTwoPlayersClientGameTest` (pixel counts and screenshots). By hand: `./gradlew runServer`,
  `./gradlew runClient`, `./gradlew runSecondClient`, then follow `tests/manual/TOR-05-F31gzCt.md`.
- A hand-played look at the armor: not done, no person was at the computer. Checked instead by the client game
  tests and their screenshots. By hand: `./gradlew runClient`.
