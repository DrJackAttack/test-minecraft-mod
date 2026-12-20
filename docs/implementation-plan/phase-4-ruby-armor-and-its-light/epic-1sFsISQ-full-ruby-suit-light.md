# Epic 1sFsISQ: The full ruby suit's light

**Phase:** 4 — Ruby armor and its light
**Status:** Implemented — 2026-12-19
**Dependencies:** Epic 8eYMuov (the four pieces of ruby armor), Epic 3WAQqIv (checks with several players and server restarts)
**Planned by:** DrJackAttack
**Planned:** 2026-12-19
**Plan branch:** docs/ruby-armor

---

## Description

Makes a player who wears all four pieces of ruby armor give off light level 15, fading with distance like
glowstone's light (ConOps Scenario 7, Scenario 4 step 7; vision goals G8 and G5). It is real light: it keeps
away hostile mobs that need darkness, and other players see it. It moves with the player, works underwater,
and goes out when any piece comes off. The armor itself looks normal, with no shine of its own.

The light must leave nothing behind in the world, even after the server is killed. Minecraft has no built-in
light that follows a player, so how to make it is the main risk. Two candidates:

- **Add the light inside the game's light engine.** Changes no blocks, so water and plants are safe. Needs the
  mod's first mixin (code that alters Minecraft itself), on both the server and the game. Minecraft saves light
  levels with the world, so the suit's light must be kept out of the save or cleared on load.
- **Place invisible light blocks.** Simpler, but changes the world: a crash can leave blocks behind, and water
  and plants need special care.

The light engine is the preferred candidate, not a settled choice. Start with a small trial of the crash case
(TOR-06-7T1Pznc) and the water case (TOR-06-ROFrTkD, TOR-06-0bM0GDG), then choose and record the decision in
`docs/design-notes.md`.

TOR-06-9ke6PXw uses a zombie spawner on purpose: Minecraft never spawns wild mobs within 24 blocks of a player,
so a check without a spawner would pass even with no light.


## Requirements Anchors

> The TOR requirement IDs listed below are the acceptance criteria and verification baseline for
> this epic. Each ID maps to a Gherkin scenario in the referenced feature file, which is the only
> place its title and text live.
> `/peak-workflow:start-epic` reads each TOR's Given/When/Then to drive implementation and tests.
> `/peak-workflow:wrapup-epic` independently verifies each TOR's Given/When/Then is satisfied.

| TOR ID | Feature File |
|--------|--------------|
| TOR-06-ilDRbKl | `docs/requirements/06-ruby-suit-light.feature.md` |
| TOR-06-jZgZajQ | `docs/requirements/06-ruby-suit-light.feature.md` |
| TOR-06-PSKCpRm | `docs/requirements/06-ruby-suit-light.feature.md` |
| TOR-06-6eyylCD | `docs/requirements/06-ruby-suit-light.feature.md` |
| TOR-06-ROFrTkD | `docs/requirements/06-ruby-suit-light.feature.md` |
| TOR-06-9ke6PXw | `docs/requirements/06-ruby-suit-light.feature.md` |
| TOR-06-0bM0GDG | `docs/requirements/06-ruby-suit-light.feature.md` |
| TOR-06-7T1Pznc | `docs/requirements/06-ruby-suit-light.feature.md` |
| TOR-06-pI2j2hg | `docs/requirements/06-ruby-suit-light.feature.md` |

## Key Components

The exact files depend on the trial above. These assume the light engine is chosen.

### Shared code (game and server)

- `src/main/java/io/github/drjackattack/rubygear/light/` — decides who wears the full suit, tracks where each
  suit's light is, and moves or ends it when the player moves, takes a piece off, dies, changes dimension, or
  leaves
- `src/main/java/io/github/drjackattack/rubygear/RubyGear.java` — registers the light
- `src/main/java/io/github/drjackattack/rubygear/mixin/`, `src/main/resources/rubygear.mixins.json`,
  `src/main/resources/fabric.mod.json` — the mixin into the light engine, and its registration

### Client code (game only)

- `src/client/java/io/github/drjackattack/rubygear/client/` — shows the light around each wearer, including
  other players

### Tests

- `src/gametest/` — light level at and around the player compared with glowstone, every three-piece combination,
  moving, taking pieces off, underwater, a zombie spawner, and the place unchanged after each way the light ends;
  an installed-server test that kills and restarts the server; and a check with three players and two suits
- `docs/architecture.md`, `docs/design-notes.md` — how the light works, and why it was built that way
