# Epic 8eYMuov: Ruby armor — Complete

**Completed:** 2026-12-19
**Verified by:** Independent review via `/peak-workflow:wrapup-epic 8eYMuov` (model: claude-opus-5-5, fresh session)

## Deferrals
Count: 0 (undisclosed: 0, waived: 0, fixed at wrapup: 0, amended: 0, pending: 0)

None

## What Was Built

The Ruby Helmet, Chestplate, Leggings, and Boots, crafted from 24 rubies in all. They protect like netherite, take
enchantments like gold, last like diamond, are repaired with rubies, accept armor trims, and burn in lava. They have
their own names, inventory and worn textures, and creative menu places. They give no light; that is Epic 1sFsISQ.

## Key Files

| File | Purpose |
|------|---------|
| `src/main/java/io/github/drjackattack/rubygear/registry/RubyItems.java` | Armor material, repair tag, four items, creative menu places |
| `src/main/resources/data/rubygear/` | Recipes, recipe unlocks, repair tag |
| `src/main/resources/data/minecraft/tags/item/` | The game's armor tags, which feed trims and enchanting |
| `src/main/resources/assets/rubygear/` | Names, item models with trims, equipment asset, textures |
| `src/gametest/java/io/github/drjackattack/rubygear/test/RubyArmor*.java` | Server and client game tests |
| `tests/manual/TOR-05-F31gzCt.md` | Two-player checklist, not yet performed |

## Key Decisions

- Item ids are permanent: `rubygear:ruby_helmet`, `ruby_chestplate`, `ruby_leggings`, `ruby_boots`. Epic 1sFsISQ
  needs these four.
- One `ArmorMaterial`, with its values read from the game's own materials.
- Armor repair has its own tag, `rubygear:repairs_ruby_armor`.
- Worn looks are checked by counting screenshot pixels by hue. A client test that changes the view calls
  `WornLooks.showNormal` before it ends.

## Requirements Implemented

| TOR ID | Title | Feature File | Verdict | Test Reference |
|--------|-------|--------------|---------|----------------|
| TOR-05-99otP9O | The mod shall let a player craft each piece of ruby armor at a crafting table from rubies in the usual shape for that piece | `docs/requirements/05-ruby-armor.feature.md` | PASS | RubyArmorServerGameTest.java:70 |
| TOR-05-gpmGIdw | The mod shall unlock the recipes for all four pieces of ruby armor in the recipe book when a player first picks up a Ruby | `docs/requirements/05-ruby-armor.feature.md` | PASS | RubyArmorServerGameTest.java:119 |
| TOR-05-GxMzsbN | Each piece of ruby armor shall protect its wearer from damage and knockback as well as the netherite piece of the same kind | `docs/requirements/05-ruby-armor.feature.md` | PASS | RubyArmorProtectionClientGameTest.java:17 |
| TOR-05-aPyLOtu | Each piece of ruby armor shall show its protection values when the player points at it in the inventory | `docs/requirements/05-ruby-armor.feature.md` | PASS | RubyArmorProtectionValuesClientGameTest.java:28 |
| TOR-05-DEwkqvP | Each piece of ruby armor shall take enchantments as well as the golden piece of the same kind, and better than the netherite one | `docs/requirements/05-ruby-armor.feature.md` | PASS | RubyArmorServerGameTest.java:156 |
| TOR-05-EISCf7w | Each piece of ruby armor shall withstand the same amount of wear as the diamond piece of the same kind, less than the netherite one | `docs/requirements/05-ruby-armor.feature.md` | PASS | RubyArmorServerGameTest.java:179 |
| TOR-05-VOaFAX2 | The mod shall let a player repair damaged ruby armor with rubies on an anvil, keeping its enchantments | `docs/requirements/05-ruby-armor.feature.md` | PASS | RubyArmorServerGameTest.java:204 |
| TOR-05-5dYbbdf | Ruby armor shall burn up when dropped in lava | `docs/requirements/05-ruby-armor.feature.md` | PASS | RubyArmorServerGameTest.java:243 |
| TOR-05-Ib7KvMZ | The mod shall show each piece of ruby armor with its own English name and its own texture, in the inventory and when worn | `docs/requirements/05-ruby-armor.feature.md` | PASS | RubyArmorNamesAndLooksClientGameTest.java:26 |
| TOR-05-ee0SfIe | The mod shall let a player decorate each piece of ruby armor with the game's armor trims at a smithing table | `docs/requirements/05-ruby-armor.feature.md` | PASS | RubyArmorTrimClientGameTest.java:32 |
| TOR-05-J2X7MMN | The mod shall list each piece of ruby armor in the creative menu, in the same tabs as the diamond piece of the same kind | `docs/requirements/05-ruby-armor.feature.md` | PASS | RubyArmorCreativeMenuClientGameTest.java:26 |
| TOR-05-F31gzCt | The mod shall show players on a server the ruby armor that other players wear | `docs/requirements/05-ruby-armor.feature.md` | NOT OBSERVED | tests/manual/TOR-05-F31gzCt.md; FriendClientGameTest.java:135 |

## Requirement Changes

None

## Verification Summary

### Counts
- TOR Requirements: 11/12 PASS, 0 FAIL, 0 CANNOT VERIFY; 1 not observed (TOR-05-F31gzCt, provisional run)
- Quality Gates: 5/5 PASS (build, lint, server, client, and installed game tests)
- Tests: 24 server game tests passed; client and installed suites exit 0; 0 skipped, 0 failed

The installed game tests were not run again: their evidence is the build's saved run on the same code
(2026-12-20T03:12Z, exit 0).

### Highlights
- ✅ TOR-05-GxMzsbN — health lost and knockback are identical to netherite for each piece, and lower than with no armor
- ✅ TOR-05-EISCf7w — ruby and diamond break after the same hits (363/528/495/429); netherite lasts longer
- ✅ TOR-05-DEwkqvP — within 2.4% of gold and above netherite for every piece in the wrapup run
- ✅ TOR-05-Ib7KvMZ, TOR-05-ee0SfIe — inventory, worn, and trimmed looks checked by pixel counts; sample screenshots viewed
- ⚠️ TOR-05-F31gzCt — not observed by a person; the automated two-game check passed and its screenshots show each piece

### Conclusion
Eleven requirements have system-level tests that mirror their Given/When/Then, pass, and exercise the real items; the
recipes, unlocks, and trim models also match Minecraft 26.4's own diamond files. TOR-05-F31gzCt still needs a person to
follow its checklist and is recorded as unverified.

### Manual verification performed: No

## Not proven for real

- TOR-05-F31gzCt — a person must watch another player put on each piece. Checked instead by the friend's game in
  `runTwoPlayersClientGameTest`. Follow `tests/manual/TOR-05-F31gzCt.md`, then run
  `/peak-workflow:wrapup-epic 8eYMuov reverify TOR-05-F31gzCt`.
- A hand-played look at the armor in `./gradlew runClient`. Checked instead by the client game tests and screenshots.

## Design choices the requirements didn't dictate

- Diamond's equip sound — `RubyItems.java:72` — serves TOR-05-Ib7KvMZ
- A separate repair tag for armor — `RubyItems.java:59` — serves TOR-05-VOaFAX2
- Each piece sits right after its diamond counterpart — `RubyItems.java:95-98` — serves TOR-05-J2X7MMN
- Diamond trim uses the normal palette, not the darker one — `models/item/ruby_*_diamond_trim.json` — serves TOR-05-ee0SfIe
- A baby-sized worn texture is included — `equipment/ruby.json` — serves TOR-05-Ib7KvMZ

## Seen but not fixed

- `ServerRestartClientGameTest` (earlier epic) failed once during the build session, by the implementer's handoff, and
  passed on the next run. It may recur under load.
- The Ruby Hoe enchanting check (TOR-03-3CnRvjW, earlier epic) was up to 4.5% below gold in recorded runs, close to its
  5% limit.

## Known Issues / Follow-ups

- The armor enchanting test is random, with the sample size and limit its requirement sets. From four recorded runs, a
  false failure is estimated at about 1 run in 100.
