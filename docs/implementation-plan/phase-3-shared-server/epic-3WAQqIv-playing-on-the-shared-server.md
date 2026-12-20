# Epic 3WAQqIv: Playing on the shared server

**Phase:** 3 — Shared server
**Status:** Implemented — 2026-12-19
**Dependencies:** Epic VTPmirY (the Ruby and ruby ore), Epic OvQhTkN (ruby sword and tools)
**Planned by:** DrJackAttack
**Planned:** 2026-12-17
**Plan branch:** docs/ruby-gear-mvp

---

## Description

Proves that the group can trust the mod with the world they already have (ConOps Scenarios 4 and 6; vision
goals G5 and G7). Ruby gear works the same on a server as alone, nothing is lost when players leave or the
server restarts, and adding the mod to an existing world changes only areas explored afterwards.

Minecraft is expected to provide most of this behavior once the ore and gear exist, so the work is mainly
tests that drive a real server, plus fixes for anything they find.

Two points to settle in the start-epic plan: how to run checks that need two players at once (for example,
two development games joined to a `./gradlew runServer` server), and how to make the saved world without
Ruby Gear. TOR-04-P71Nw1n is operator-observed: the user watches another player hold and swing ruby gear.

## Requirements Anchors

> The TOR requirement IDs listed below are the acceptance criteria and verification baseline for
> this epic. Each ID maps to a Gherkin scenario in the referenced feature file, which is the only
> place its title and text live.
> `/peak-workflow:start-epic` reads each TOR's Given/When/Then to drive implementation and tests.
> `/peak-workflow:wrapup-epic` independently verifies each TOR's Given/When/Then is satisfied.

| TOR ID | Feature File |
|--------|--------------|
| TOR-04-Gs69jYs | `docs/requirements/04-shared-server.feature.md` |
| TOR-04-FlFoXgz | `docs/requirements/04-shared-server.feature.md` |
| TOR-04-P71Nw1n | `docs/requirements/04-shared-server.feature.md` |
| TOR-04-iXygDk5 | `docs/requirements/04-shared-server.feature.md` |
| TOR-04-Uo10Qf9 | `docs/requirements/04-shared-server.feature.md` |
| TOR-04-Er1a7tr | `docs/requirements/04-shared-server.feature.md` |
| TOR-04-H6z1cmz | `docs/requirements/04-shared-server.feature.md` |

## Key Components

- `src/gametest/` — tests against a running server: passing a worn, enchanted sword between players, damage
  compared with single-player, restart and rejoin, and ore in new terrain of an existing world
- `src/gametest/resources/` — a small world saved without Ruby Gear, with explored terrain, a build, a chest
  with items, and a player with items, plus a note on how it was made
- `build.gradle` — a second development player for two-player checks, if the plan calls for it
- `docs/architecture.md` — how to run the two-player checks
- `src/main/java/<package>/`, `src/client/java/<package>/` — fixes only, where a test finds a problem
