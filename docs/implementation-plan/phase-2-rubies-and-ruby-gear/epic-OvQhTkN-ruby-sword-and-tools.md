# Epic OvQhTkN: Ruby sword and tools

**Phase:** 2 — Rubies and ruby gear
**Status:** Implemented — 2026-12-17
**Dependencies:** Epic VTPmirY (the Ruby and ruby ore)
**Planned by:** DrJackAttack
**Planned:** 2026-12-17
**Plan branch:** docs/ruby-gear-mvp

---

## Description

Adds the Ruby Sword, Pickaxe, Axe, Shovel, and Hoe, crafted from rubies and sticks (ConOps Scenarios 2
and 3; vision goals G2, G3, and G4). They match netherite in damage and mining speed, so choosing between
the two comes down to real differences: ruby takes enchantments as well as gold does, while netherite
lasts longer and survives lava.

This epic also owns TOR-02-9cH14cw, the ore's normal drop. Epic VTPmirY builds that drop, but the
requirement includes mining with a Ruby Pickaxe, which first exists here.

The internal names of the five items are permanent once a world uses them.

## Requirements Anchors

> The TOR requirement IDs listed below are the acceptance criteria and verification baseline for
> this epic. Each ID maps to a Gherkin scenario in the referenced feature file, which is the only
> place its title and text live.
> `/peak-workflow:start-epic` reads each TOR's Given/When/Then to drive implementation and tests.
> `/peak-workflow:wrapup-epic` independently verifies each TOR's Given/When/Then is satisfied.

| TOR ID | Feature File |
|--------|--------------|
| TOR-02-9cH14cw | `docs/requirements/02-ruby-ore.feature.md` |
| TOR-03-kyOgeB7 | `docs/requirements/03-ruby-gear.feature.md` |
| TOR-03-Z7XcPOR | `docs/requirements/03-ruby-gear.feature.md` |
| TOR-03-fXbGxwE | `docs/requirements/03-ruby-gear.feature.md` |
| TOR-03-JwNxaWV | `docs/requirements/03-ruby-gear.feature.md` |
| TOR-03-EHaFvyt | `docs/requirements/03-ruby-gear.feature.md` |
| TOR-03-Fh98EXE | `docs/requirements/03-ruby-gear.feature.md` |
| TOR-03-3CnRvjW | `docs/requirements/03-ruby-gear.feature.md` |
| TOR-03-qNymktZ | `docs/requirements/03-ruby-gear.feature.md` |
| TOR-03-F6TacfK | `docs/requirements/03-ruby-gear.feature.md` |
| TOR-03-KCokYKS | `docs/requirements/03-ruby-gear.feature.md` |
| TOR-03-9PbcFtd | `docs/requirements/03-ruby-gear.feature.md` |
| TOR-03-c4PYYXY | `docs/requirements/03-ruby-gear.feature.md` |

## Key Components

Check the data folder names and formats against the 26.4 Fabric docs before writing them.

- `src/main/java/<package>/` (ruby material and items) — one ruby material (netherite damage, speed, and
  mining level; gold enchanting; diamond durability; repaired with rubies) and five items that use it, added
  to the creative menu tabs that hold their diamond counterparts
- `src/main/resources/data/rubygear/recipe/` — the five crafting recipes
- `src/main/resources/data/rubygear/advancement/recipes/` — unlocks all five recipes when a player first
  picks up a Ruby
- `src/main/resources/data/minecraft/tags/item/` — marks each item as a sword, pickaxe, axe, shovel, or hoe
  so that Minecraft's enchanting rules apply
- `src/main/resources/data/rubygear/tags/item/` — the items that repair ruby gear
- `src/main/resources/assets/rubygear/` — names, models, and 16×16 textures with ruby heads and wooden handles
- `src/gametest/` — crafting, recipe unlocks, damage, mining speed, durability, enchanting averages, anvil
  repair, and lava; client tests for names, textures, shown attack damage, and the creative menu
