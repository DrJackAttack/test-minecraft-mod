# Epic VTPmirY: Ruby ore and rubies — Implemented

**Implemented:** 2026-12-17
**Branch:** `feature/epic-VTPmirY-ruby-ore-and-rubies`

## What Was Built

The Ruby and both versions of ruby ore. The ore generates deep in newly generated Overworld terrain (below
height 16, about half as common as diamond ore, the stone or deepslate version to match the rock). It needs
a diamond pickaxe or better, drops like diamond ore (Fortune, Silk Touch, 3–7 experience), and smelts into a
Ruby. All three have English names, their own pinkish-red textures, and places in the creative menu right
after their diamond counterparts.

## Deferrals

Count: 0

None

## Key Files

| File | Purpose |
|------|---------|
| `src/main/java/io/github/drjackattack/rubygear/registry/RubyBlocks.java` | Registers `rubygear:ruby_ore` and `rubygear:deepslate_ruby_ore` with diamond ore's settings |
| `src/main/java/io/github/drjackattack/rubygear/registry/RubyItems.java` | Registers `rubygear:ruby` and the two block items; adds all three to the creative menu |
| `src/main/java/io/github/drjackattack/rubygear/registry/RubyWorldGen.java` | Adds the placed feature `rubygear:ore_ruby` to every Overworld biome |
| `src/main/java/io/github/drjackattack/rubygear/RubyGear.java` | Calls the three `register()` methods after the startup line |
| `src/main/resources/data/rubygear/worldgen/feature/ore_ruby.json` | Vein size 8; diamond's four targets (stone, deepslate, tuff by height) |
| `src/main/resources/data/rubygear/worldgen/placed_feature/ore_ruby.json` | 6 veins per chunk, trapezoid from −144 to 13 |
| `src/main/resources/data/rubygear/loot_table/blocks/*.json` | Silk Touch drops the block; otherwise 1 Ruby with Fortune `ore_drops` |
| `src/main/resources/data/rubygear/recipe/*.json` | Smelting and blasting each ore into a Ruby (diamond's times and experience) |
| `src/main/resources/data/minecraft/tags/block/mineable/pickaxe.json`, `needs_diamond_tool.json` | Pickaxe, diamond or better |
| `src/main/resources/assets/rubygear/` | English names, blockstates, block and item models, item definitions, three textures |
| `src/gametest/java/io/github/drjackattack/rubygear/test/RubyOreServerGameTest.java` | Mining with iron, Silk Touch, Fortune III; smelting |
| `src/gametest/java/io/github/drjackattack/rubygear/test/RubyOreGenerationClientGameTest.java` | 1,024 new chunks: presence, height, ratio to diamond, version per rock |
| `src/gametest/java/io/github/drjackattack/rubygear/test/RubyNamesAndLooksClientGameTest.java` | Names and textures in the inventory and placed in the world |
| `src/gametest/java/io/github/drjackattack/rubygear/test/RubyCreativeMenuClientGameTest.java` | Creative menu tabs |
| `src/gametest/java/io/github/drjackattack/rubygear/test/RubyOreLooksClientGameTest.java` | The ruby-beside-redstone scene and its screenshot for the operator |
| `src/gametest/resources/fabric.mod.json` | Lists the five new test classes |
| `tests/manual/TOR-02-KfFaNDK.md` | Operator checklist for telling ruby ore from redstone ore by eye |
| `docs/architecture.md`, `CHANGELOG.md` | Data folders, ids, Fabric features; 0.1.0 entries |

## Spec Deviations

| TOR ID | As-Written | As-Implemented | Reason |
|--------|------------|----------------|--------|

None. Every TOR was implemented as its Given/When/Then reads.

## Key Decisions

- **Ids are permanent:** `rubygear:ruby`, `rubygear:ruby_ore`, `rubygear:deepslate_ruby_ore`, and the
  feature `rubygear:ore_ruby`.
- **Copy diamond ore, from the 26.4 game files.** 26.4 renamed data folders (`worldgen/feature`, not
  `configured_feature`), and registration uses `BlockItemId`. Loot tables, ore targets, block settings, and
  recipes are copied from the game's own diamond files, so ruby ore behaves like diamond ore, including
  tuff (the deepslate version below height 4, the stone version above) and diorite/andesite/granite blobs
  (count as stone, so the stone version). `./gradlew genSources` gives readable Minecraft code.
- **Height:** veins start at most at height 13; an `ore` vein of size 8 reaches 1 block above its start
  (`OreFeature.place`), so nothing reaches 16.
- **Rarity:** 6 veins per chunk gave 53% of diamond ore's blocks on seed `rubygear` (13,200 to 24,673); 4
  gave 36%.
- **Textures:** the ore models draw the game's own `stone`/`deepslate` texture with the mod's gem overlay on
  top (two model elements), so no Mojang pixels are copied. 26.4 puts see-through quads in the cutout
  layer by itself, so there is no client render-layer code. Textures were drawn by a small Java program
  (not kept in the repository): outlined pink diamond-shaped gems with a white shine, unlike redstone's
  scattered red specks.
- **Creative menu:** `CreativeModeTabEvents.MODIFY_OUTPUT_ALL` inserts each ruby item after its diamond
  counterpart in any tab that holds that, so a tab added later is covered too.
- **Mining tests** use Fabric's `FakePlayer` in survival with `gameMode.destroyBlock`, the server's own
  player block-breaking path (tool checks, enchantments, drops, experience orbs).
- **Generation test judging the rock:** an ore is judged only when every rock block next to it is plain
  stone (or every one plain deepslate), at least 3, and none from heights 0–7. Two earlier, looser rules
  failed on correct ore: a vein in tuff later surrounded by an andesite blob, and stone-version ore inside a
  diorite blob within deepslate. Generation order between chunks varies, so counts vary by a few between
  runs on the same seed.
- **Re-checked TOR-01-AffKL3E** (epic x1PxazV): with blocks and items registered, a player without the mod
  still sees Ruby Gear's own message; `runInstalledGameTests` passes.
- Recipe-book unlocks for the smelting recipes were not added; the recipe-book requirement
  (TOR-03-Z7XcPOR) is about ruby gear and belongs to epic OvQhTkN.
- `TaskCreate` was not available in this session; the plan's numbered steps served as the task list.

## TOR Coverage (self-assessment)

This is the implementer's own assessment; `/peak-workflow:wrapup-epic` re-verifies every TOR.

| TOR ID | Verdict | Test | Implementation |
|--------|---------|------|----------------|
| TOR-02-sRS82pk | PASS | `RubyOreGenerationClientGameTest.java:26` (13,200 ruby ore, 0 at height ≥ 16) | `placed_feature/ore_ruby.json`, `RubyWorldGen.java:24` |
| TOR-02-JWzTeum | PASS | `RubyOreGenerationClientGameTest.java:26` (53%) | `placed_feature/ore_ruby.json` (count 6) |
| TOR-02-AkRqHKL | PASS | `RubyOreGenerationClientGameTest.java:26` (14 judged in stone, about 10,060 in deepslate, 0 wrong; a deliberate mix-up of the targets was caught: 14 wrong) | `feature/ore_ruby.json` targets |
| TOR-02-KfFaNDK | PASS (operator-observed pending) | `tests/manual/TOR-02-KfFaNDK.md`; scene and screenshot `RubyOreLooksClientGameTest.java:13` | `assets/rubygear/textures/block/*_overlay.png`, block models |
| TOR-02-nxxCcaK | PASS | `RubyOreServerGameTest.java:41` (removing `needs_diamond_tool` makes it fail) | `RubyBlocks.java:27`, `tags/block/needs_diamond_tool.json` |
| TOR-02-pjsofQF | PASS | `RubyOreServerGameTest.java:78` (1,000 + 1,000 blocks) | `loot_table/blocks/*.json` (`ore_drops`) |
| TOR-02-gEglwHz | PASS | `RubyOreServerGameTest.java:58` | `loot_table/blocks/*.json` (`can_silk_touch`) |
| TOR-02-P03NUzM | PASS | `RubyOreServerGameTest.java:105` | `recipe/ruby_from_smelting_*.json` |
| TOR-02-UD3tbmb | PASS | `RubyNamesAndLooksClientGameTest.java:38` | `lang/en_us.json`, models, item definitions, textures |
| TOR-02-VQFBZzT | PASS | `RubyCreativeMenuClientGameTest.java:23` | `RubyItems.java:32` |

## Verification Results (self-assessment)

| Gate | Result |
|------|--------|
| Lint (`./gradlew lint`) | PASS |
| Build and server game tests (`./gradlew build`) | PASS — 8 of 8 (4 new) |
| Client game tests (`./gradlew runClientGameTest`) | PASS — 3 runs in a row after the last test change |
| Installed game tests (`./gradlew runInstalledGameTests`) | PASS — installed game, installed server, missing-mod message |
| In-game check (`./gradlew runClient`) | CANNOT VERIFY by the implementer, who cannot play the game by hand. The client game tests drive a real game; their screenshots (ores placed in the world, items in the inventory, the torchlight scene) show correct textures and names. The owner's look is still needed for TOR-02-KfFaNDK. |
| Traceability greps | PASS — every TOR cited; no new test file without a cite; no unfinished-work markers |
