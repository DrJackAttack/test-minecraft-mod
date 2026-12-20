# Epic 8eYMuov: Ruby armor

**Phase:** 4 — Ruby armor and its light
**Status:** Implemented — 2026-12-19
**Dependencies:** Epic OvQhTkN (ruby items and how they are registered), Epic 3WAQqIv (checks with two players)
**Planned by:** DrJackAttack
**Planned:** 2026-12-19
**Plan branch:** docs/ruby-armor

---

## Description

Adds the Ruby Helmet, Chestplate, Leggings, and Boots, crafted from 24 rubies in all (ConOps Scenario 7;
vision goals G2 to G5). They protect like netherite, so choosing between the two comes down to the same
differences as for the sword and tools: ruby takes enchantments as well as gold does, while netherite lasts
longer and survives lava. Like the game's other armor, they accept armor trims.

This epic gives no light: the full suit's light is Epic 1sFsISQ, which needs these four pieces.

TOR-05-F31gzCt is operator-observed: the user watches another player put on each piece on a server, using
the two-player setup from Epic 3WAQqIv.

The internal names of the four items (`rubygear:ruby_helmet`, `ruby_chestplate`, `ruby_leggings`,
`ruby_boots`) are permanent once a world uses them.


## Requirements Anchors

> The TOR requirement IDs listed below are the acceptance criteria and verification baseline for
> this epic. Each ID maps to a Gherkin scenario in the referenced feature file, which is the only
> place its title and text live.
> `/peak-workflow:start-epic` reads each TOR's Given/When/Then to drive implementation and tests.
> `/peak-workflow:wrapup-epic` independently verifies each TOR's Given/When/Then is satisfied.

| TOR ID | Feature File |
|--------|--------------|
| TOR-05-99otP9O | `docs/requirements/05-ruby-armor.feature.md` |
| TOR-05-gpmGIdw | `docs/requirements/05-ruby-armor.feature.md` |
| TOR-05-GxMzsbN | `docs/requirements/05-ruby-armor.feature.md` |
| TOR-05-aPyLOtu | `docs/requirements/05-ruby-armor.feature.md` |
| TOR-05-DEwkqvP | `docs/requirements/05-ruby-armor.feature.md` |
| TOR-05-EISCf7w | `docs/requirements/05-ruby-armor.feature.md` |
| TOR-05-VOaFAX2 | `docs/requirements/05-ruby-armor.feature.md` |
| TOR-05-5dYbbdf | `docs/requirements/05-ruby-armor.feature.md` |
| TOR-05-Ib7KvMZ | `docs/requirements/05-ruby-armor.feature.md` |
| TOR-05-ee0SfIe | `docs/requirements/05-ruby-armor.feature.md` |
| TOR-05-J2X7MMN | `docs/requirements/05-ruby-armor.feature.md` |
| TOR-05-F31gzCt | `docs/requirements/05-ruby-armor.feature.md` |

## Key Components

Check the data folder names and formats against the 26.4 game files before writing them.

- `src/main/java/io/github/drjackattack/rubygear/registry/RubyItems.java` — one ruby armor material
  (netherite protection, toughness, and knockback resistance; gold enchanting; diamond durability; repaired
  with rubies; not fire resistant) and four items that use it, each placed after its diamond counterpart in
  the creative menu
- `src/main/resources/data/rubygear/recipe/` — the four crafting recipes
- `src/main/resources/data/rubygear/advancement/recipes/` — unlocks all four recipes when a player first
  picks up a Ruby
- `src/main/resources/data/minecraft/tags/item/` — marks each item as head, chest, leg, or foot armor, and as
  armor that accepts trims, so that Minecraft's enchanting and trim rules apply
- `src/main/resources/assets/rubygear/` — names, item models (with trims), inventory textures, and the textures
  shown when worn
- `src/gametest/` — crafting, recipe unlocks, damage and knockback compared with netherite, enchanting averages,
  durability, anvil repair, lava, and trims; client tests for names, textures in the inventory and when worn,
  shown protection values, and the creative menu
- `tests/manual/TOR-05-F31gzCt.md` — the two-player checklist
