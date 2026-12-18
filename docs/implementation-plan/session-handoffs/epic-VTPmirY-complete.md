# Epic VTPmirY: Ruby ore and rubies — Complete

**Completed:** 2026-12-17
**Verified by:** Independent review via `/peak-workflow:wrapup-epic VTPmirY` (model: claude-opus-5-5, fresh session)

## Deferrals
Count: 0 (undisclosed: 0, waived: 0, fixed at wrapup: 0, amended: 0, pending: 0)

None

## What Was Built

The Ruby and both versions of ruby ore. The ore generates deep in newly generated Overworld terrain (below
height 16, about half as common as diamond ore, the stone or deepslate version to match the rock), needs a
diamond pickaxe or better, drops like diamond ore (Fortune, Silk Touch, 3–7 experience), and smelts into a
Ruby. All three have English names, their own pinkish-red textures that are easy to tell from redstone ore,
and places in the creative menu right after their diamond counterparts.

## Key Files

| File | Purpose |
|------|---------|
| `src/main/java/io/github/drjackattack/rubygear/registry/RubyBlocks.java` | Registers `rubygear:ruby_ore` and `rubygear:deepslate_ruby_ore` with diamond ore's settings |
| `src/main/java/io/github/drjackattack/rubygear/registry/RubyItems.java` | Registers `rubygear:ruby` and the two block items; adds all three to the creative menu |
| `src/main/java/io/github/drjackattack/rubygear/registry/RubyWorldGen.java` | Adds the placed feature `rubygear:ore_ruby` to every Overworld biome |
| `src/main/resources/data/rubygear/worldgen/` | Vein (size 8, diamond's targets) and placement (6 per chunk, −144 to 13) |
| `src/main/resources/data/rubygear/loot_table/blocks/*.json` | Silk Touch drops the block; otherwise 1 Ruby with Fortune `ore_drops` |
| `src/main/resources/data/rubygear/recipe/*.json` | Smelting and blasting each ore into a Ruby |
| `src/main/resources/data/minecraft/tags/block/` | `mineable/pickaxe`, `needs_diamond_tool` |
| `src/main/resources/assets/rubygear/` | English names, blockstates, models, item definitions, three textures |
| `src/gametest/java/io/github/drjackattack/rubygear/test/RubyOre*.java`, `RubyNamesAndLooksClientGameTest.java`, `RubyCreativeMenuClientGameTest.java` | Game tests for every TOR |
| `tests/manual/TOR-02-KfFaNDK.md` | Operator checklist for telling ruby ore from redstone ore by eye |

## Key Decisions

- **Ids are permanent:** `rubygear:ruby`, `rubygear:ruby_ore`, `rubygear:deepslate_ruby_ore`, and the
  feature `rubygear:ore_ruby`.
- **Copy diamond ore from the 26.4 game files:** loot tables, ore targets, block settings, and recipes, so
  ruby ore behaves like diamond ore. 26.4 data folder names differ from older guides (`worldgen/feature`).
- **Ore textures** are the mod's gem overlay drawn over the game's own `stone`/`deepslate` texture (two
  model elements); 26.4 needs no render-layer code for the see-through overlay.
- **Creative menu:** `CreativeModeTabEvents.MODIFY_OUTPUT_ALL` inserts each ruby item after its diamond
  counterpart in any tab that holds it.
- **Mining tests** use Fabric's `FakePlayer` in survival through the server's own block-breaking path.

## Requirements Implemented

| TOR ID | Title | Feature File | Verdict | Test Reference |
|--------|-------|--------------|---------|----------------|
| TOR-02-sRS82pk | The mod shall generate ruby ore underground in newly generated Overworld terrain, only below height 16 | `docs/requirements/02-ruby-ore.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/RubyOreGenerationClientGameTest.java:26 |
| TOR-02-JWzTeum | The mod shall make ruby ore about half as common as diamond ore, between a quarter and three quarters as many blocks | `docs/requirements/02-ruby-ore.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/RubyOreGenerationClientGameTest.java:26 |
| TOR-02-AkRqHKL | The mod shall generate ruby ore in the version that matches the surrounding rock, stone or deepslate | `docs/requirements/02-ruby-ore.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/RubyOreGenerationClientGameTest.java:26 |
| TOR-02-KfFaNDK | The mod shall make both versions of ruby ore easy to tell apart from redstone ore by sight | `docs/requirements/02-ruby-ore.feature.md` | PASS | tests/manual/TOR-02-KfFaNDK.md (operator-observed) |
| TOR-02-nxxCcaK | Ruby ore shall drop nothing when mined with anything less than a diamond pickaxe | `docs/requirements/02-ruby-ore.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/RubyOreServerGameTest.java:41 |
| TOR-02-pjsofQF | Ruby ore shall give extra rubies with Fortune at the same rate as diamond ore gives extra diamonds | `docs/requirements/02-ruby-ore.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/RubyOreServerGameTest.java:78 |
| TOR-02-gEglwHz | Ruby ore shall drop the ore block itself when mined with a Silk Touch pickaxe | `docs/requirements/02-ruby-ore.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/RubyOreServerGameTest.java:58 |
| TOR-02-P03NUzM | The mod shall let a player smelt either version of ruby ore into a Ruby in a furnace | `docs/requirements/02-ruby-ore.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/RubyOreServerGameTest.java:105 |
| TOR-02-UD3tbmb | The mod shall show the Ruby and both versions of ruby ore with their own English names and their own textures | `docs/requirements/02-ruby-ore.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/RubyNamesAndLooksClientGameTest.java:38 |
| TOR-02-VQFBZzT | The mod shall list the Ruby and both versions of ruby ore in the creative menu, in the same tabs as their diamond counterparts | `docs/requirements/02-ruby-ore.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/RubyCreativeMenuClientGameTest.java:175 |

## Requirement Changes

None

## Verification Summary

### Counts
- TOR Requirements: 10/10 PASS, 0 FAIL, 0 CANNOT VERIFY (0 waived, 0 fixed at wrapup, 0 amended, 0 pending)
- Quality Gates: 5/5 PASS (lint, build and server game tests, client game tests, installed game tests, in-game check); N/A: UX Baseline, Access-control, Removal
- Tests: 8 server game tests passed, client and installed game tests passed; 0 skipped, 0 failed

### Highlights
- ✅ TOR-02-sRS82pk, TOR-02-JWzTeum, TOR-02-AkRqHKL — 1,024 new chunks: 13,198 ruby ore to 24,670 diamond ore (53%), none at height 16 or above, none in the wrong version (RubyOreGenerationClientGameTest.java:26, placed_feature/ore_ruby.json, feature/ore_ruby.json)
- ✅ TOR-02-nxxCcaK, TOR-02-gEglwHz, TOR-02-pjsofQF — survival player mining through the server's own path with iron, Silk Touch, and Fortune III pickaxes (RubyOreServerGameTest.java:41/58/78, loot_table/blocks/*.json, needs_diamond_tool.json)
- ✅ TOR-02-UD3tbmb, TOR-02-VQFBZzT — exact English names, own overlay textures, every tab that holds the diamond counterpart (RubyNamesAndLooksClientGameTest.java:38, RubyCreativeMenuClientGameTest.java:175, RubyItems.java:129)
- ✅ TOR-02-KfFaNDK — operator-observed: "Yes — easy to tell apart" (both ruby ores picked out, no redstone ore taken for ruby), in `./gradlew runClient` per tests/manual/TOR-02-KfFaNDK.md
- ✅ No deferrals disclosed, none found; the implementer's open in-game check was completed at wrapup

### Conclusion
Every requirement has a game test (or, for the look requirement, a checklist) that mirrors its
Given/When/Then and passed when run independently in a real game and server, and the code and data files
realize the behavior. The one operator-observed requirement was confirmed by the owner in the running game.

### Manual verification performed: No

## Design choices the requirements didn't dictate

- 6 veins per chunk, vein size 8, half of air-exposed ore discarded — `src/main/resources/data/rubygear/worldgen/placed_feature/ore_ruby.json:5`, `worldgen/feature/ore_ruby.json:3` — serves TOR-02-JWzTeum
- Veins start at heights −144 to 13 on a trapezoid — `worldgen/placed_feature/ore_ruby.json:14` — serves TOR-02-sRS82pk
- In tuff and other height-specific rock, the version follows height (deepslate below 4) — `worldgen/feature/ore_ruby.json:21` — serves TOR-02-AkRqHKL
- Blasting recipes too, with diamond's cooking time and experience — `src/main/resources/data/rubygear/recipe/ruby_from_blasting_*.json` — serves TOR-02-P03NUzM
- Diamond ore's hardness (3.0, deepslate 4.5) and 3–7 experience — `src/main/java/io/github/drjackattack/rubygear/registry/RubyBlocks.java:66` — serves TOR-02-nxxCcaK
- Each ruby item is placed right after its diamond counterpart in any tab, modded tabs included — `src/main/java/io/github/drjackattack/rubygear/registry/RubyItems.java:129` — serves TOR-02-VQFBZzT

## Seen but not fixed

- "Could not authorize you against Realms" (401) in the client game test log — the development game has no Minecraft account; not this epic's

## Known Issues / Follow-ups

- `RubyNamesAndLooksClientGameTest` checks the ore items' inventory texture only against the missing-texture pattern; their own overlay is proven by the placed-block check (same model).
- The generation test judges only about 14 ores as sitting in plain stone per run (about 10,000 in deepslate); enough to catch a mix-up, but a small sample.
