# Epic OvQhTkN: Ruby sword and tools — Complete

**Completed:** 2026-12-18
**Verified by:** Independent review via `/peak-workflow:wrapup-epic OvQhTkN` (model: claude-opus-5-5, fresh session)

## Deferrals
Count: 0 (undisclosed: 0, waived: 0, fixed at wrapup: 0, amended: 0, pending: 0)

None

## What Was Built

The Ruby Sword, Pickaxe, Axe, Shovel, and Hoe, crafted from rubies and sticks in the diamond shapes, with
their recipes unlocked in the recipe book when a player first picks up a Ruby. They hit, recharge, and mine
like netherite, and the Ruby Pickaxe collects everything a netherite one does; they enchant like gold, last as
long as diamond, are repaired with rubies on an anvil, and burn in lava. Each has an English name, its own
texture, and a place in the creative menu right after its diamond counterpart.

## Key Files

| File | Purpose |
|------|---------|
| `src/main/java/io/github/drjackattack/rubygear/registry/RubyItems.java` | `RUBY_MATERIAL`, the tag `RUBY_TOOL_MATERIALS`, the five items, creative-menu placement |
| `src/main/resources/data/rubygear/recipe/ruby_{sword,pickaxe,axe,shovel,hoe}.json` | Crafting recipes (diamond's shapes) |
| `src/main/resources/data/rubygear/advancement/recipes/{combat,tools}/ruby_*.json` | Recipe-book unlocks on holding a Ruby |
| `src/main/resources/data/rubygear/tags/item/ruby_tool_materials.json` | The Ruby: crafts and repairs ruby gear |
| `src/main/resources/data/minecraft/tags/item/{swords,pickaxes,axes,shovels,hoes}.json` | Each item in its kind's tag (enchanting and tool rules) |
| `src/main/resources/assets/rubygear/{items,models/item,textures/item}/ruby_*` | Item definitions, handheld models, 16×16 textures |
| `src/main/resources/assets/rubygear/lang/en_us.json` | Five names, plus the tag's name |
| `src/gametest/java/io/github/drjackattack/rubygear/test/TestPlayer.java` | Helper: a real survival server player for server tests |
| `src/gametest/java/io/github/drjackattack/rubygear/test/RubyGearServerGameTest.java` | Crafting, unlocks, hits, mining speed, pickaxe drops, enchanting, durability, anvil, lava |
| `src/gametest/java/io/github/drjackattack/rubygear/test/RubyGear{NamesAndLooks,AttackDamage,CreativeMenu}ClientGameTest.java` | Names and textures, tooltip attack damage, creative menu |

## Key Decisions

- Ids are permanent: `rubygear:ruby_sword`, `ruby_pickaxe`, `ruby_axe`, `ruby_shovel`, `ruby_hoe`, and the tag
  `rubygear:ruby_tool_materials`.
- One `ToolMaterial` built from the game's own values: netherite tier, speed, and damage bonus; gold
  enchantability; diamond durability; no `fireResistant()`. Each item uses the netherite item's damage and
  speed baselines.
- `TestPlayer` (a real `ServerPlayer` over an in-memory connection) drives the server tests, because Fabric's
  `FakePlayer` opens no menus and does not tick.

## Requirements Implemented

| TOR ID | Title | Feature File | Verdict | Test Reference |
|--------|-------|--------------|---------|----------------|
| TOR-02-9cH14cw | Ruby ore shall drop one Ruby and as much experience as diamond ore when mined with a diamond pickaxe or better | `docs/requirements/02-ruby-ore.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/RubyOreServerGameTest.java:58 |
| TOR-03-kyOgeB7 | The mod shall let a player craft each piece of ruby gear at a crafting table from rubies and sticks in the usual shape for that item | `docs/requirements/03-ruby-gear.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/RubyGearServerGameTest.java:81 |
| TOR-03-Z7XcPOR | The mod shall unlock the recipes for all five pieces of ruby gear in the recipe book when a player first picks up a Ruby | `docs/requirements/03-ruby-gear.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/RubyGearServerGameTest.java:140 |
| TOR-03-fXbGxwE | Each piece of ruby gear shall match the netherite item of the same kind in attack damage and attack speed | `docs/requirements/03-ruby-gear.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/RubyGearServerGameTest.java:177 |
| TOR-03-JwNxaWV | Each piece of ruby gear shall show its attack damage when the player points at it in the inventory | `docs/requirements/03-ruby-gear.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/RubyGearAttackDamageClientGameTest.java:26 |
| TOR-03-EHaFvyt | Each ruby tool shall mine as fast as the netherite tool of the same kind | `docs/requirements/03-ruby-gear.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/RubyGearServerGameTest.java:250 |
| TOR-03-Fh98EXE | The Ruby Pickaxe shall collect every block that a netherite pickaxe can collect, including obsidian | `docs/requirements/03-ruby-gear.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/RubyGearServerGameTest.java:273 |
| TOR-03-3CnRvjW | Each piece of ruby gear shall take enchantments as well as the golden item of the same kind, and better than the netherite one | `docs/requirements/03-ruby-gear.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/RubyGearServerGameTest.java:330 |
| TOR-03-qNymktZ | Each piece of ruby gear shall last for the same number of uses as the diamond item of the same kind, fewer than the netherite one | `docs/requirements/03-ruby-gear.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/RubyGearServerGameTest.java:389 |
| TOR-03-F6TacfK | The mod shall let a player repair worn ruby gear with rubies on an anvil, keeping its enchantments | `docs/requirements/03-ruby-gear.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/RubyGearServerGameTest.java:410 |
| TOR-03-KCokYKS | Rubies and ruby gear shall burn up when dropped in lava | `docs/requirements/03-ruby-gear.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/RubyGearServerGameTest.java:449 |
| TOR-03-9PbcFtd | The mod shall show each piece of ruby gear with its own English name and its own texture | `docs/requirements/03-ruby-gear.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/RubyGearNamesAndLooksClientGameTest.java:25 |
| TOR-03-c4PYYXY | The mod shall list each piece of ruby gear in the creative menu, in the same tabs as the diamond item of the same kind | `docs/requirements/03-ruby-gear.feature.md` | PASS | src/gametest/java/io/github/drjackattack/rubygear/test/RubyGearCreativeMenuClientGameTest.java:26 |

## Requirement Changes

None

## Verification Summary

### Counts
- TOR Requirements: 13/13 PASS, 0 FAIL, 0 CANNOT VERIFY (0 waived, 0 fixed at wrapup, 0 amended, 0 pending)
- Quality Gates: 4/4 PASS (Lint, Build + server game tests, Client game tests, Installed game tests); N/A — UX Baseline, Access-control, Removal, Deferred-value
- Tests: 18 server game tests passed; client game tests passed (10 classes); installed game tests passed; 0 skipped, 0 failed

### Highlights
- ✅ TOR-03-Fh98EXE — the Ruby Pickaxe gave the same drops as a netherite pickaxe on all 481 blocks that need a pickaxe, obsidian and ancient debris included (RubyGearServerGameTest.java:273, RubyItems.java:36)
- ✅ TOR-03-3CnRvjW — 1,000 enchantings each: ruby 6.47–6.63 average levels, gold 6.41–6.63, netherite 6.08–6.22 (RubyGearServerGameTest.java:330)
- ✅ TOR-03-fXbGxwE / TOR-03-JwNxaWV — full-strength hits and recharge time match netherite; the tooltip shows "8 Attack Damage / 1.6 Attack Speed" for the Ruby Sword, as for the Netherite Sword (screenshot checked)
- ✅ TOR-03-9PbcFtd / TOR-03-c4PYYXY — client tests check each name, own texture in inventory and hand, and every creative tab holding the diamond counterpart
- 🔧 Lava test strengthened during wrapup — it now also checks the player did not pick a dropped item back up, so "destroyed" cannot pass by pickup (not a TOR verdict change)

### Conclusion
Every one of the 13 requirements has a test that names it, mirrors its Given/When/Then, and passes in a real
running game, and the implementation realizes each behavior through one ruby material built from the game's
own netherite, gold, and diamond values. Every gate re-ran green and matches the implementer's self-assessment.

### Manual verification performed: No

## Design choices the requirements didn't dictate

- Ruby gear crafts and repairs from the tag `#rubygear:ruby_tool_materials` (only the Ruby today), not the Ruby item directly — `RubyItems.java:29` — serves TOR-03-F6TacfK, TOR-03-kyOgeB7
- Recipes unlock when a Ruby enters the inventory by any means, not only by pickup — `advancement/recipes/*/ruby_*.json` — serves TOR-03-Z7XcPOR
- Ruby gear sits right after each diamond item in the creative menu — `RubyItems.java:62-66` — serves TOR-03-c4PYYXY

## Seen but not fixed

None

## Known Issues / Follow-ups

- This branch was cut from `feature/epic-VTPmirY-ruby-ore-and-rubies` while its PR #1 into `develop` was open,
  so it carries VTPmirY's commits too.
- The owner's own in-game look at the textures (`./gradlew runClient`) has not been done; the client-test
  screenshots stand in for it.
