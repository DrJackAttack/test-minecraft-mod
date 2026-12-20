# Ruby Gear — Architecture Document

> **Note:** This document describes the as-built system after epics 1sFsISQ (the full ruby suit's light),
> 3WAQqIv (playing on the shared server), OvQhTkN (ruby sword and tools), 8eYMuov (ruby armor), VTPmirY
> (ruby ore and rubies) and x1PxazV (walking skeleton). Run
> `/peak-workflow:refresh-docs` after completing further epics.

---

## 1. System Overview

Ruby Gear is a Minecraft: Java Edition mod that adds ruby ore, a ruby gem, a ruby sword, ruby
tools, and ruby armor. The owner and their friends use it in single-player worlds and on a shared multiplayer server.
It ships as one `.jar` file that Fabric Loader loads into the game on every player's computer and on
the server.

---

## 2. Tech Stack

| Layer | Technology | Purpose |
|---|---|---|
| Game | Minecraft: Java Edition 26.4 | The program the mod runs inside |
| Language | Java 25 | Mod code |
| Mod loader | Fabric Loader 0.20.1 | Loads the mod into Minecraft |
| Mod library | Fabric API 0.169.4+26.4 (pinned in `gradle.properties`) | Registration, events, and game test support |
| Build | Gradle 9.8.2 (through the wrapper) with Fabric Loom 1.19.7 | Builds the mod `.jar` and launches the development game |
| Lint | Checkstyle 14.5.0 (`./gradlew lint`) | Checks the style of all Java code; `./gradlew build` runs it too |
| Tests | Fabric game tests (`src/gametest`) | Automated checks inside a real running Minecraft |

Minecraft, Fabric, Loom, and Checkstyle versions are set in `gradle.properties`; the Gradle version is set
in `gradle/wrapper/gradle-wrapper.properties`.

---

## 3. Data Sources

No database. Minecraft saves the mod's items and blocks in the world itself.

The mod's game data is in `src/main/resources/data/`. Minecraft 26.4 folder names differ from older
guides (for example `worldgen/feature`, not `configured_feature`); copy from the 26.4 game files.

| Folder | Holds |
|---|---|
| `data/rubygear/loot_table/blocks/` | What each ore drops: itself with Silk Touch, otherwise one Ruby with Fortune's `ore_drops` bonus (copied from diamond ore) |
| `data/rubygear/recipe/` | Smelting and blasting each ore into a Ruby; crafting the nine pieces of ruby gear, five tools and four armor pieces (diamond's shapes, rubies for diamonds) |
| `data/rubygear/advancement/recipes/` | Unlocks each ruby gear recipe in the recipe book when the player first holds a Ruby (copied from the diamond gear's) |
| `data/rubygear/tags/item/ruby_tool_materials.json` | The items that craft and repair the ruby sword and tools: the Ruby |
| `data/minecraft/tags/item/` | `swords`, `pickaxes`, `axes`, `shovels`, `hoes`, `head_armor`, `chest_armor`, `leg_armor`, `foot_armor`: each ruby item in its kind's tag, so the game's enchanting, tool, and trim rules apply |
| `data/rubygear/tags/item/repairs_ruby_armor.json` | The items that repair ruby armor: the Ruby |
| `data/rubygear/worldgen/feature/ore_ruby.json` | One ore vein: size 8, the stone version in stone and the deepslate version in deepslate (diamond's targets) |
| `data/rubygear/worldgen/placed_feature/ore_ruby.json` | 6 veins per chunk, starting at heights −144 to 13 (trapezoid). A vein reaches at most 1 block above its start, so no ruby ore is at height 16 or above |
| `data/minecraft/tags/block/` | `mineable/pickaxe` and `needs_diamond_tool`: without a diamond pickaxe or better, the ore breaks and drops nothing |

The game files are in `~/.gradle/caches/fabric-loom/26.4/minecraft-client.jar`; `./gradlew genSources`
makes readable Minecraft code.

---

## 4. API Design

Ids come from `RubyGear.id(path)`, which gives `rubygear:<path>`. They are permanent once a world uses
them: changing one loses that block or item from every world.

| Id | What it is | Registered in |
|---|---|---|
| `rubygear:ruby` | The Ruby | `registry/RubyItems` |
| `rubygear:ruby_ore` | Ruby Ore, a block and its item | `registry/RubyBlocks`, `registry/RubyItems` |
| `rubygear:deepslate_ruby_ore` | Deepslate Ruby Ore, a block and its item | `registry/RubyBlocks`, `registry/RubyItems` |
| `rubygear:ore_ruby` | The placed ore feature added to every Overworld biome | `registry/RubyWorldGen` |
| `rubygear:ruby_sword`, `ruby_pickaxe`, `ruby_axe`, `ruby_shovel`, `ruby_hoe` | Ruby gear | `registry/RubyItems` |
| `rubygear:ruby_helmet`, `ruby_chestplate`, `ruby_leggings`, `ruby_boots` | Ruby armor | `registry/RubyItems` |

| Fabric API feature | Used for |
|---|---|
| Login networking (`ServerLoginNetworking`, `ClientLoginNetworking`) | The missing-mod check, on the channel `rubygear:presence` |
| Creative tabs (`CreativeModeTabEvents.MODIFY_OUTPUT_ALL`) | Each ruby item goes right after its diamond counterpart, in every tab that holds that |
| Biome modifications (`BiomeModifications.addFeature`) | Ruby ore in every Overworld biome, in the underground ores step |
| Server and client game tests, `FakePlayer` | The tests in `src/gametest`; `FakePlayer` mines through the server's own player path |

Ore textures are an overlay of the mod's own gems drawn over the game's own `stone` and `deepslate`
textures (two model elements); 26.4 renders the see-through overlay without any render-layer code.

---

## 5. Backend Architecture

### Where code lives

| Folder | Holds | Loaded by |
|---|---|---|
| `src/main/java` | Shared code | The game and the server |
| `src/main/resources` | `fabric.mod.json`, game data (`data/`), and textures, models, and English text (`assets/`) | The game and the server |
| `src/client/java` | Code that uses client-only classes | The game only |
| `src/gametest` | The game tests, a separate mod with the id `rubygear-test` | Test runs only; never in the released `.jar` |

The package is `io.github.drjackattack.rubygear`; client code adds `.client` and tests add `.test`.

### Entry points and registration

- `RubyGear.onInitialize` runs in the game and on the server. It writes the startup line first, then
  calls the `register()` method of each part of the mod. A new part is a class with a static
  `register()` and one line here.
- `RubyGearClient.onInitializeClient` runs in the game only and registers the client half.
- The version is written once, in `gradle.properties`. The build copies it into `fabric.mod.json`, and
  `RubyGear.version()` reads it back from Fabric Loader.

### Ruby gear

`RubyItems.RUBY_MATERIAL` is one `ToolMaterial` built from the game's own values: netherite's tier
(`incorrect_for_netherite_tool`), mining speed (9.0) and damage bonus (4.0); gold's enchantability (22);
diamond's durability (1561); repaired with `#rubygear:ruby_tool_materials`. Each item uses the netherite
item's own damage and speed baselines (sword 3/−2.4, pickaxe 1/−2.8, axe 5/−3, shovel 1.5/−3, hoe −4/0).
The items are not fire resistant, so they burn in lava like the Ruby.

### Ruby armor

`RubyItems.RUBY_ARMOR_MATERIAL` is one `ArmorMaterial` built from the game's own values: netherite's defense
(helmet 3, chestplate 8, leggings 6, boots 3), toughness (3) and knockback resistance (0.1); gold's
enchantability (25); diamond's durability factor (33); diamond's equip sound; repaired with
`#rubygear:repairs_ruby_armor`. The items are not fire resistant.

The worn look is the equipment asset `assets/rubygear/equipment/ruby.json`, with textures under
`textures/entity/equipment/` for adults (`humanoid`, `humanoid_leggings`) and babies (`humanoid_baby`). Each
item model in `assets/rubygear/items/` picks a trimmed model by the trim's material; the trim layer itself
is the game's own. Ruby armor is in the game's four armor tags, which already feed its trim and enchantment
tags.

### The full suit's light

The light is a layer of its own, added where light is read. It is never written into Minecraft's light data,
so it is not saved with the world, not sent to players, and places no blocks.

| Part | Does |
|---|---|
| `light/SuitLight` | One suit's light: the levels in a 29 × 29 × 29 box around the wearer's block, spread by the block light engine's rules. The wearer's own block counts as having no shape, as glowstone has none. Loads no chunk |
| `light/SuitLights` | All suit lights of one world's block light engine. Replaced as one array, so any thread may read it. Spreads again when a wearer moves to another block, when a block changes within reach, and every 10 ticks while a chunk was missing |
| `light/SuitLit` | The interface a light engine gets from the mixin, so `SuitLightTracker` can reach the suits' lights of a world's block light engine |
| `light/SuitLightTracker` | Each tick, the wearers of a world: alive, not spectating, all four pieces on. Registered for server ticks by `RubyGear` |
| `client/SuitLightView` | The same update for the player's game each client tick, then has the changed 16-block sections drawn again |
| `mixin/LightEngineMixin` | `LightEngine.getLightValue` returns the higher of the world's level and the suits'; `checkBlock` reports block changes |
| `mixin/BlockStateBaseMixin` | `randomTick` and `canSurvive` run as if no one wore a suit |

The server and every player's game work out the light by themselves from the armor each player wears, so no
packet of the mod's own carries it. Everything that reads light through `getLightValue` sees it: drawing, the
F3 screen, monster spawning, and light checks in commands. Saving chunks, light packets, and the engine's own
spreading read the raw data and do not. The mixins are listed in `src/main/resources/rubygear.mixins.json`.

### Missing-mod check

`ModPresenceCheck` asks each joining game a question during login. `RubyGearClient` answers it. A game
without the mod reports that it does not know the question, and the server disconnects it with a message
that names Ruby Gear and its version. Login comes before Fabric compares the two sides' blocks and
items, so this message is the one the player sees. It is plain text because that player's game has none
of the mod's translations.

### Tests

Every test drives a running Minecraft and cites the requirement it checks.

| Command | What runs | Use it for |
|---|---|---|
| `./gradlew build` | A server test (`@GameTest` method) on a development server | Blocks, items, and rules in the world |
| `./gradlew runClientGameTest` | A client test (`FabricClientGameTest`) in a development game | Screens, and what a player sees and does |
| `./gradlew runInstalledGameTests` | The client tests that need it, in a game with the built `.jar` in its `mods` folder | Installing, and playing on a separate server |

`runInstalledGameTests` is made of five runs, each with its own game and server folders under `build/run/`:

| Task | Plays |
|---|---|
| `runInstalledClientGameTest` | Alone and on a server: installing, damage against single-player, restart and rejoin, and no light left after the server is killed |
| `runMissingModClientGameTest` | Joining a server from a game without Ruby Gear |
| `runTwoPlayersClientGameTest` | Two games on one server |
| `runExistingWorldClientGameTest` | Adding the mod to a saved world made without it |
| `runThreePlayersClientGameTest` | Three games on one server: two players in the full suit, one who checks what they see |

- **Two players:** the first game starts the friend's game itself (`SecondGame`), with its own folder, mods,
  and player name; its output is in `build/run/friendClient/game-output.log`. The two keep in step through
  small files (`Signals`). What a player sees or gets still comes only from the server. The three-player run
  starts its two other games the same way, one after the other (`build/run/wearerClient`, `keeperClient`).
- **Dark places:** `DarkCave` builds closed stone rooms by commands and reads light maps to compare.
- **A world without Ruby Gear:** kept in `src/gametest/resources/existing-world/` (its `README.md` says how
  it was made; `./gradlew makeExistingWorld` makes it anew). The test compares saved chunks block by block,
  reading the world's files (`SavedWorld`).
- Test classes load in runs without Ruby Gear too, so no static field in `src/gametest` may use the mod's
  classes.
- **By hand, with two windows:** `./gradlew runServer`, `./gradlew runClient`, and `./gradlew runSecondClient`
  (player `Friend`, folder `run/second`). Requirements that a person judges (`operator-observed`) have their
  checklists in `tests/manual/`: `TOR-02-KfFaNDK.md`, `TOR-04-P71Nw1n.md` (two windows), and `TOR-05-F31gzCt.md`.

- New test classes are listed in `src/gametest/resources/fabric.mod.json`.
- `TestPlayer` joins a server test as a real survival `ServerPlayer` over an in-memory connection, so menus
  (crafting table, enchanting table, anvil), item pickup, recipe unlocks and attack recharge work as for a
  real player. Fabric's `FakePlayer` opens no menus and does not tick; the ore tests still use it for
  block breaking.
- Server tests share `TestArea` (the stone floor and the 1,000-fold enchanting). Client tests share
  `InventoryView` (items, textures and tooltips in the inventory) and `WornLooks`, which has the player put
  armor on, looks at them from the front, and counts the screenshot's pixels by hue: ruby, emerald, and the
  missing-texture magenta.
- `TestRun.current()` says which of these runs a client test is in; a test returns at once in a run it
  is not for.
- `InstalledServer` starts a dedicated server in its own process, open only to this computer, and always
  stops it.
- A test for an installed run calls `TestRun.recordPassed` last, and its task in `build.gradle` names it
  in `requirePassed`. The task fails if a named test did not finish.

---

## 6. Frontend Architecture

N/A — no user interface

---

## 7. Background Services

N/A — the mod runs only inside Minecraft

---

## 8. Container / Infrastructure

- **Build:** `build.gradle`, with all versions in `gradle.properties`.
  `gradle/gradle-daemon-jvm.properties` makes Gradle use JDK 25.
- **Style:** Checkstyle, with the rules in `config/checkstyle/checkstyle.xml`, run by `./gradlew lint`.
- **Released file:** `build/libs/rubygear-<version>.jar`.
- **CI:** GitHub Actions (`.github/workflows/build.yml`) compiles the mod and its tests on pull requests,
  pushes to `main` and `develop`, and `v*` tags. It runs no tests and publishes nothing; the game tests
  run on a maintainer's computer.

---

## 9. Security & Access

The mod has no accounts or secrets. The line it logs when it turns a player away holds no name or
address. The missing-mod check helps friends install the right files; it is not a security barrier, as a
changed game could answer it. Use Minecraft's own whitelist to control who may join.
