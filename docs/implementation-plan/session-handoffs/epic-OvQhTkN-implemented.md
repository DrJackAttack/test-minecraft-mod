# Epic OvQhTkN: Ruby sword and tools — Implemented

**Implemented:** 2026-12-17
**Branch:** `feature/epic-OvQhTkN-ruby-sword-and-tools` (cut from `feature/epic-VTPmirY-ruby-ore-and-rubies`,
because VTPmirY's PR #1 into `develop` was still open; owner's choice at start)

## What Was Built

The Ruby Sword, Pickaxe, Axe, Shovel, and Hoe, crafted from rubies and sticks in the diamond shapes, with
their recipes unlocked when a player first picks up a Ruby. They hit, recharge, and mine like netherite, and
the Ruby Pickaxe collects everything a netherite one does. They enchant like gold, last as long as diamond,
are repaired with rubies on an anvil, and burn in lava. Each has an English name, its own texture, and a
place in the creative menu after its diamond counterpart.

## Deferrals

Count: 0

None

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
| `src/gametest/java/io/github/drjackattack/rubygear/test/RubyOreServerGameTest.java` | Added: ore drop with diamond, netherite, and ruby pickaxes |
| `src/gametest/java/io/github/drjackattack/rubygear/test/RubyGear{NamesAndLooks,AttackDamage,CreativeMenu}ClientGameTest.java` | Names and textures, tooltip attack damage, creative menu |
| `src/gametest/resources/fabric.mod.json` | Lists the four new test classes |
| `docs/architecture.md`, `CHANGELOG.md` | Ruby gear data, ids, material values, `TestPlayer`; 0.1.0 entries |

## Spec Deviations

| TOR ID | As-Written | As-Implemented | Reason |
|--------|------------|----------------|--------|

None. Every TOR was implemented as its Given/When/Then reads.

## Key Decisions

- **Ids are permanent:** `rubygear:ruby_sword`, `ruby_pickaxe`, `ruby_axe`, `ruby_shovel`, `ruby_hoe`, and the
  tag `rubygear:ruby_tool_materials`.
- **One material from the game's own values:** `new ToolMaterial(incorrect_for_netherite_tool,
  DIAMOND.durability(), NETHERITE.speed(), NETHERITE.attackDamageBonus(), GOLD.enchantmentValue(), …)`. Each
  item uses the netherite item's damage and speed baselines from 26.4 `Items.java` (the netherite hoe's
  differ from the diamond hoe's: −4/0). No `fireResistant()`, so ruby gear burns in lava.
- **Recipes and unlocks copied from 26.4's diamond gear files**, with `#rubygear:ruby_tool_materials` in
  place of `#minecraft:diamond_tool_materials`.
- **Textures** were drawn by a small throwaway Java program (not kept): ruby heads in the Ruby's own palette
  on wooden handles. No Mojang pixels were copied.
- **`TestPlayer`, not `FakePlayer`, for the gear tests.** Fabric's `FakePlayer` opens no menus and does not
  tick. `TestPlayer` joins a real `ServerPlayer` over an in-memory connection, as 26.4's own
  `GameTestHelper.makeMockServerPlayerInLevel` does, but in survival mode. Once per game tick it runs the
  player's tick (what a connected client causes) and then the test's own per-tick step, in that order: the
  framework's per-tick actions run in no fixed order.
- **Hits in the durability test** go to one golem that is healed between hits, with `damageCooldownTime`
  cleared. A creature refuses a second hit within its cooldown, and a refused hit wears no weapon.
- **Mining speed** is compared as the game's own mining progress per tick (`getDestroyProgress`) for the
  player holding each tool, turned into ticks to break.
- **Pickaxe drops** are compared for every block in `mineable/pickaxe` that needs the right tool (481 in
  26.4). Each block is mined up to 200 times per pickaxe until both have dropped the same kinds of item,
  because some drops are random (gilded blackstone).
- **The tests were checked to fail on a wrong material:** netherite durability, diamond speed and damage,
  and a fire-resistant sword made the durability, mining-speed, hit, and lava tests fail, as they should.
- `TaskCreate` was not available in this session; the plan's numbered steps served as the task list.

## TOR Coverage (self-assessment)

This is the implementer's own assessment; `/peak-workflow:wrapup-epic` re-verifies every TOR.

| TOR ID | Verdict | Test | Implementation |
|--------|---------|------|----------------|
| TOR-02-9cH14cw | PASS | `RubyOreServerGameTest.java:58` (50 × both ores × 3 pickaxes: one Ruby, 3–7 experience) | `RubyItems.java:36` (netherite tier), VTPmirY's loot tables |
| TOR-03-kyOgeB7 | PASS | `RubyGearServerGameTest.java:81` (crafting table menu; amounts 2/1, 3/2, 3/2, 1/2, 2/2) | `recipe/ruby_*.json`, `tags/item/ruby_tool_materials.json` |
| TOR-03-Z7XcPOR | PASS | `RubyGearServerGameTest.java:140` (new player picks up a Ruby; all five recipes in its recipe book) | `advancement/recipes/*/ruby_*.json` |
| TOR-03-fXbGxwE | PASS | `RubyGearServerGameTest.java:177` (full-strength hits on an iron golem; ticks to recharge) | `RubyItems.java:36-50` |
| TOR-03-JwNxaWV | PASS | `RubyGearAttackDamageClientGameTest.java:26` (cursor over each slot; tooltip line, e.g. "8 Attack Damage") | `RubyItems.java:36-50` |
| TOR-03-EHaFvyt | PASS | `RubyGearServerGameTest.java:250` (deepslate, oak log, dirt, hay block) | `RubyItems.java:36` (speed 9.0) |
| TOR-03-Fh98EXE | PASS | `RubyGearServerGameTest.java:273` (481 blocks, obsidian and ancient debris included) | `RubyItems.java:36` (netherite tier), `tags/item/pickaxes.json` |
| TOR-03-3CnRvjW | PASS | `RubyGearServerGameTest.java:330` (1,000 enchantings each, 15 bookshelves; ruby within 2% of gold, above netherite) | `RubyItems.java:36` (enchantability 22), item kind tags |
| TOR-03-qNymktZ | PASS | `RubyGearServerGameTest.java:389` (ruby = diamond, netherite longer) | `RubyItems.java:36` (durability 1561) |
| TOR-03-F6TacfK | PASS | `RubyGearServerGameTest.java:410` (anvil menu, rubies, 30 levels) | `RubyItems.java:36` (repaired with `#rubygear:ruby_tool_materials`) |
| TOR-03-KCokYKS | PASS | `RubyGearServerGameTest.java:449` (player drops each into a lava pool; all six destroyed) | `RubyItems.java:41-50` (no `fireResistant()`) |
| TOR-03-9PbcFtd | PASS | `RubyGearNamesAndLooksClientGameTest.java:25` (names; own texture in inventory and first-person hand) | `lang/en_us.json`, `items/`, `models/item/`, `textures/item/` |
| TOR-03-c4PYYXY | PASS | `RubyGearCreativeMenuClientGameTest.java:26` | `RubyItems.java:62-66` |

## Verification Results (self-assessment)

| Gate | Result |
|------|--------|
| Lint (`./gradlew lint`) | PASS |
| Build and server game tests (`./gradlew build`) | PASS — 18 of 18 (10 new) |
| Client game tests (`./gradlew runClientGameTest`) | PASS — 10 classes, 3 new |
| Installed game tests (`./gradlew runInstalledGameTests`) | PASS — installed game, installed server, missing-mod message |
| Console errors | PASS — no warning or error from the mod. The one dev warning this epic caused (the new item tag had no name) was fixed by naming the tag |
| In-game check (`./gradlew runClient`) | CANNOT VERIFY by the implementer, who cannot play the game by hand. The client game tests drive a real game; their screenshots (inventory, tooltip while hovering, each item in hand, creative menu) show the names, textures, and attack damage. The owner's look at the textures is still wanted |
| Traceability greps | PASS — every TOR cited; the only new file without a cite is the helper `TestPlayer.java`; no unfinished-work markers |
