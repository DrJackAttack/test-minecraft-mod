# Epic x1PxazV: Walking skeleton

**Phase:** 1 — Foundation
**Status:** Implemented — 2026-12-17
**Dependencies:** —
**Planned by:** DrJackAttack
**Planned:** 2026-12-17
**Plan branch:** docs/ruby-gear-mvp
**Walking skeleton:** yes

---

## Description

Stands the mod up end to end with no items, blocks, or game rules: a Gradle build that produces one
`.jar`, which loads in the game and on a dedicated server, writes `Ruby Gear v<version> starting` to
the game log, and turns away players who do not have the mod. It gives friends a file that installs in
one step, and gives every later epic a proven place to add content and tests.

This epic establishes the pattern later epics follow: where shared, client-only, and test code live, how
content is registered, and how a server test and a client test each drive the running game. Once it is
complete, `docs/architecture.md` records that pattern.

The project has no code yet. Start from Fabric's 26.4 example mod template (see CLAUDE.md) and keep the
existing `CLAUDE.md`, `README.md`, `CHANGELOG.md`, `.gitattributes`, and `docs/`.

**Values to settle in `CLAUDE.md`.** Replace each `TBD — set by the walking-skeleton epic` with the
real command, path, or mechanism:

- Local Environment: how the build is pointed at JDK 25 (the default `java` is version 8)
- Logging convention, "Configured at": the path of the main entry-point class
- Verification & Quality Gates: the lint / format command
- Verification Before Commit, step 2: the same lint command
- Release Protocol note: what CI does for branch pushes and tags. Confirm the CI provider with the user in
  the start-epic plan before setting it up

**Missing-mod message.** At this point the mod registers no items or blocks, so Fabric's own check for
mismatched content cannot turn a player away. The server needs its own check while a player connects.
Place it as early in the connection as Fabric allows, because Fabric's generic message could otherwise
appear first once later epics add content.

## Requirements Anchors

> The TOR requirement IDs listed below are the acceptance criteria and verification baseline for
> this epic. Each ID maps to a Gherkin scenario in the referenced feature file, which is the only
> place its title and text live.
> `/peak-workflow:start-epic` reads each TOR's Given/When/Then to drive implementation and tests.
> `/peak-workflow:wrapup-epic` independently verifies each TOR's Given/When/Then is satisfied.

| TOR ID | Feature File |
|--------|--------------|
| TOR-01-lET7fvV | `docs/requirements/01-install-and-start.feature.md` |
| TOR-01-8lrPLaS | `docs/requirements/01-install-and-start.feature.md` |
| TOR-01-jhd532h | `docs/requirements/01-install-and-start.feature.md` |
| TOR-01-AffKL3E | `docs/requirements/01-install-and-start.feature.md` |
| TOR-01-6y7q2lC | `docs/requirements/01-install-and-start.feature.md` |
| TOR-01-mSGTOkz | `docs/requirements/01-install-and-start.feature.md` |

## Key Components

Paths follow the 26.4 template's layout; confirm them against the template when the epic starts. The Java
package name is chosen in this epic.

- `build.gradle`, `settings.gradle`, `gradlew`, `gradlew.bat`, `gradle/wrapper/` — Fabric Loom build for
  Java 25, with the lint task and game test setup
- `gradle.properties` — `version` (the single source of truth), and the Minecraft, Loader, and Fabric API
  versions
- `.gitignore` — `.gradle/`, `build/`, `run/`, editor files, `.env` files
- `src/main/resources/fabric.mod.json` — mod id `rubygear`, version filled in at build time, entry points,
  required Minecraft, Java, Loader, and Fabric API versions
- `src/main/java/<package>/RubyGear.java` — main entry point: the logger and the startup line
- `src/main/java/<package>/` (connection check) — turns away players without the mod, with a message that
  names Ruby Gear and says to install it
- `src/client/java/<package>/RubyGearClient.java` — client entry point: the client half of the check
- `src/main/resources/assets/rubygear/lang/en_us.json` — English text
- `src/gametest/` — server and client game tests with their own `fabric.mod.json`, run by
  `./gradlew build` and `./gradlew runClientGameTest`
- CI configuration — only for the provider the user confirms
- `CLAUDE.md` — the values listed above
