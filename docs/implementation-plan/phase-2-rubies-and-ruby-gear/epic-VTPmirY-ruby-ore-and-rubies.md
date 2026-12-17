# Epic VTPmirY: Ruby ore and rubies

**Phase:** 2 — Rubies and ruby gear
**Status:** Implemented — 2026-12-17
**Dependencies:** Epic x1PxazV (walking skeleton)
**Planned by:** DrJackAttack
**Planned:** 2026-12-17
**Plan branch:** docs/ruby-gear-mvp

---

## Description

Adds the Ruby and both versions of ruby ore, from finding the ore underground to holding a Ruby. This is
the reason to go mining again (ConOps Scenario 1; vision goals G1 and G4): the ore is deep, rarer than
diamond, needs a diamond pickaxe or better, and looks and behaves like one of Minecraft's own ores.

The ore's normal drop, one Ruby and some experience, is built here. The requirement that verifies it,
TOR-02-9cH14cw, belongs to Epic OvQhTkN because it also mines the ore with a Ruby Pickaxe.

This is the first epic to add items and blocks, so Fabric's own check for mismatched content now applies
when players join. Recheck that a player without the mod still sees Ruby Gear's message (TOR-01-AffKL3E,
owned by Epic x1PxazV).

The internal names of the Ruby and the ore blocks are permanent once a world uses them. TOR-02-KfFaNDK is
operator-observed: the user judges by eye whether ruby ore is easy to tell from redstone ore.

## Requirements Anchors

> The TOR requirement IDs listed below are the acceptance criteria and verification baseline for
> this epic. Each ID maps to a Gherkin scenario in the referenced feature file, which is the only
> place its title and text live.
> `/peak-workflow:start-epic` reads each TOR's Given/When/Then to drive implementation and tests.
> `/peak-workflow:wrapup-epic` independently verifies each TOR's Given/When/Then is satisfied.

| TOR ID | Feature File |
|--------|--------------|
| TOR-02-sRS82pk | `docs/requirements/02-ruby-ore.feature.md` |
| TOR-02-JWzTeum | `docs/requirements/02-ruby-ore.feature.md` |
| TOR-02-AkRqHKL | `docs/requirements/02-ruby-ore.feature.md` |
| TOR-02-KfFaNDK | `docs/requirements/02-ruby-ore.feature.md` |
| TOR-02-nxxCcaK | `docs/requirements/02-ruby-ore.feature.md` |
| TOR-02-pjsofQF | `docs/requirements/02-ruby-ore.feature.md` |
| TOR-02-gEglwHz | `docs/requirements/02-ruby-ore.feature.md` |
| TOR-02-P03NUzM | `docs/requirements/02-ruby-ore.feature.md` |
| TOR-02-UD3tbmb | `docs/requirements/02-ruby-ore.feature.md` |
| TOR-02-VQFBZzT | `docs/requirements/02-ruby-ore.feature.md` |

## Key Components

Check the data folder names and formats against the 26.4 Fabric docs before writing them.

- `src/main/java/<package>/` (items, blocks, ore placement) — registers `rubygear:ruby`,
  `rubygear:ruby_ore`, and `rubygear:deepslate_ruby_ore`, adds them to the creative menu tabs that hold
  their diamond counterparts, and adds the ore to Overworld generation
- `src/main/resources/data/rubygear/worldgen/` — ore shape, height (below 16), and rarity
- `src/main/resources/data/rubygear/loot_table/blocks/` — normal, Fortune, and Silk Touch drops
- `src/main/resources/data/rubygear/recipe/` — smelting each ore block into a Ruby
- `src/main/resources/data/minecraft/tags/block/` — mined with a pickaxe, diamond or better
- `src/main/resources/assets/rubygear/` — names, block states, models, and 16×16 textures in a pinkish red
- `src/gametest/` — mining, Fortune, Silk Touch, smelting, and ore counts over at least 1,000 chunks;
  client tests for names, textures, and the creative menu
