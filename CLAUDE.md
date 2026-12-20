# Ruby Gear

## Project Overview

Ruby Gear is a Minecraft: Java Edition mod that adds ruby ore, a ruby gem, a ruby sword, ruby
tools, and ruby armor. It is for the owner and their friends, who play in single-player worlds and on a shared
multiplayer server. It extends the base game's gear with a new material to find, mine, and craft.

## Tech Stack

Source: Fabric's official example mod template for Minecraft 26.4
(https://github.com/FabricMC/fabric-example-mod/tree/26.4). No peak-workflow reference sheet applies.

| Layer | Technology | Purpose |
|---|---|---|
| Game | Minecraft: Java Edition 26.4 | The program the mod runs inside |
| Language | Java 25 | Mod code |
| Mod loader | Fabric Loader 0.20.1 | Loads the mod into Minecraft |
| Mod library | Fabric API (the latest build for 26.4) | Registration, events, and game test support |
| Build | Gradle (through the wrapper, `gradlew`) with Fabric Loom | Builds the mod `.jar` and launches the development game |
| Tests | Fabric game tests (`src/gametest`) | Automated checks inside a real running Minecraft |
| Persistence | N/A — Minecraft saves items and blocks in the world itself | — |

**Mod id:** `rubygear`. It prefixes every item and block (`rubygear:ruby`). Do not change it once
anyone has a world that uses the mod: the items and blocks in that world would be lost.

## Local Environment

- **Prerequisite:** JDK 25. Eclipse Adoptium 25.0.1 is installed on the owner's Windows computer, but
  the default `java` there is version 8, which cannot run this build.
  `gradle/gradle-daemon-jvm.properties` makes Gradle find and use JDK 25 by itself, so `JAVA_HOME` can
  stay as it is.
- **Git LFS:** the tests' saved world is kept in it. Run `git lfs install` once; in a clone made
  without it, run `git lfs pull`.
- **Start the game with the mod:** `./gradlew runClient`
- **Start a development server with the mod:** `./gradlew runServer`
- **Start a second player's game beside `runClient`:** `./gradlew runSecondClient` (player `Friend`)
- **Remake the tests' world without Ruby Gear** (only for a new Minecraft version):
  `./gradlew makeExistingWorld`; see `src/gametest/resources/existing-world/README.md`
- **Tests:** `./gradlew build` runs the server game tests; `./gradlew runClientGameTest` runs the
  client game tests; `./gradlew runInstalledGameTests` plays the built `.jar` in real `mods` folders,
  with a server in a process of its own. Add `--max-workers=3` to run several games side by side.
- In PowerShell, write `.\gradlew` in place of `./gradlew`.

Verification runs against the real, running project with its real local data. Never mock the
project's own API or database to make a check pass.

Tests are requirements-based only: every test traces to a TOR and drives the running product
through an interface a person or another system uses; no unit or component tests (the full rule:
peak-workflow's start-epic plan template, "Requirements-based tests" block — plugin file
`start-epic/PLAN_TEMPLATE.md`).

## Tool Hygiene & Operability

This section declares the project's conventions for the load-bearing tool-hygiene practices.
Each line is a baseline TOR (Tool Operational Requirement, a term from RTCA DO-330) requirement source — `/peak-workflow:capture-requirements` will
ensure at least one TOR exists per active line, written in the form appropriate to the
declared mechanism. Lines marked `N/A` are skipped. Project type and Version single source
of truth are declarations, not TOR sources.

**Project type:** Library (the closest match: the mod is a `.jar` that Minecraft loads, with no
program or app screens of its own)

**Version exposure:** The `version` field in the mod's `fabric.mod.json`, filled in at build time.
Fabric Loader reports it as the version of `rubygear` in the list of loaded mods it writes to the
game log.

**Version stamped at log startup:** The first log line the mod itself writes when Minecraft loads it
includes the mod name and semantic version, in the Logging format below: an INFO record whose message
is `Ruby Gear v0.1.0 starting`.

**Version single source of truth:** `gradle.properties` (`version`)

**Logging convention:**
- Levels: DEBUG / INFO / WARN / ERROR
- Format: human-readable plain text, through SLF4J into Minecraft's own log (`logs/latest.log`)
- Configured at: the mod's main entry-point class
  (`src/main/java/io/github/drjackattack/rubygear/RubyGear.java`)

**Exit code convention:** N/A — not a CLI

**stdout / stderr discipline:** N/A

**Error message standard:** User-facing errors name the problem AND the next user action.
Example: `Ruby Gear could not read config/rubygear.json: line 4 is not valid JSON. Fix that line, or
delete the file to restore the defaults.`

## Security Baseline

These are coding-standard reminders that apply to every epic. They are NOT requirements —
TORs verify positive observable behavior, and "do not X" invariants are hard to express as
Given/When/Then. They MUST be respected during implementation and reviewed during
`/peak-workflow:wrapup-epic`.

**No `shell=True` / `eval` with user input.**
Never pass user-supplied data to a shell interpreter without escaping. In Python, prefer
`subprocess.run([...])` with a list; never `subprocess.run(cmd, shell=True)` on user input.
In Node.js, prefer `child_process.execFile` over `exec`. In .NET, set `ProcessStartInfo`
arguments through `ArgumentList`, never a concatenated command string. In any language, never use
`eval` or `Function()` constructors on user input, and never build SQL by string concatenation.

**Do not log secrets or PII.**
Tokens, passwords, API keys, session IDs, and personally identifiable information must
never appear in logs. The structured logger should redact known-sensitive keys
(`password`, `token`, `secret`, `api_key`, `authorization`, `cookie`, etc.). Review log
output during `/peak-workflow:wrapup-epic` for accidental leakage.

**No secrets committed to the repo.**
`.env`, credential files, private keys, and any configuration containing real secrets must
be in `.gitignore`. Use environment variables, secret managers, or encrypted files (e.g.,
`sops`, `age`) for sensitive configuration.

`/peak-workflow:wrapup-epic` includes these as default review items unless the project type
makes them inapplicable.

## Peak Workflow

- Product vision: `docs/product-vision-planning/product-vision.md`
- Concept of operations: `docs/product-vision-planning/concept-of-operations.md`
  (both written by `/peak-workflow:discover`)
- Requirements baseline: `docs/requirements/`
- Implementation plan: `docs/implementation-plan/` — run `/peak-workflow:status` for the dashboard

Commands:

- `/peak-workflow:discover`
- `/peak-workflow:mockup`
- `/peak-workflow:capture-requirements`
- `/peak-workflow:plan-project`
- `/peak-workflow:add`
- `/peak-workflow:triage <issue|description>`
- `/peak-workflow:start-epic <id>`
- `/peak-workflow:wrapup-epic <id>`
- `/peak-workflow:pause`
- `/peak-workflow:quick-fix <issue|description>`
- `/peak-workflow:refresh-docs`
- `/peak-workflow:status`
- `/peak-workflow:doctor`
- `/peak-workflow:setup`
- `/peak-workflow:upgrade`
- `/peak-workflow:new-project`

## Verification & Quality Gates

**Test directories:** src/gametest

Run every applicable check before marking an epic Implemented or Complete:

- **Build:** `./gradlew build`
- **Tests:** `./gradlew build` (src/gametest, server game tests); `./gradlew runClientGameTest` (src/gametest, client game tests); `./gradlew runInstalledGameTests` (src/gametest, the built `.jar` installed in a game and on a server)
- **Lint / format:** `./gradlew lint` (Checkstyle; `./gradlew build` runs it too)
- **In-game check:** `./gradlew runClient`, then find, craft, or use what the epic changed. For changes
  that affect multiplayer, also join a server started with `./gradlew runServer`.

## Important Reminders

- The mod runs on both the game client and the server. Code that uses client-only classes (rendering,
  screens, key bindings) belongs in the client source set; in shared code it crashes a dedicated server.
- Everyone who plays on the shared server needs the same Minecraft version (26.4), Fabric, Fabric API,
  and this mod.
- Most Fabric tutorials online target older Minecraft versions. Check names and build settings against
  the 26.4 template and current Fabric docs before copying them.

## Player Documentation

Players and server owners read these, so keep them true:

| File | Covers |
|---|---|
| `README.md` | Features, requirements, quick install, what is not in this version |
| `docs/installing.md` | Installing, joining and running a server, updating, removing, troubleshooting |
| `docs/playing.md` | Where to find things, recipes, stats, commands |
| `CHANGELOG.md` | What each version adds, changes, or fixes |

**Every new feature or change gets a check of all four, and the affected ones are updated on the same
branch, before it merges** — epics, quick fixes, and releases alike. That includes new items or blocks,
changed recipes, stats, world generation or messages, and new versions of the mod, Minecraft, Fabric
Loader, Fabric API, or Java (the version and the `.jar` name are written out in these files). Take the
facts from the mod's code and data, not from memory.

## Reference Materials

- Fabric documentation: https://docs.fabricmc.net/develop/
- Fabric automated testing: https://docs.fabricmc.net/develop/automatic-testing
- Fabric example mod, 26.4 branch: https://github.com/FabricMC/fabric-example-mod/tree/26.4
- Current Fabric versions: https://fabricmc.net/develop

## Git Workflow

- **Base branch:** `develop`. Epic, docs, and quick-fix branches are cut from it and merge back into it.
- **Release branch:** `main`. It receives only release merges from `develop` and tagged releases,
  never day-to-day work.
- **Epic branches:** `feature/epic-<id>-<short-name>`, where `<id>` is the epic's ID and
  `<short-name>` comes from the epic spec filename (`epic-a3f2K7p-user-auth.md` →
  `feature/epic-a3f2K7p-user-auth`).
- **Quick-fix branches:** `hotfix/issue-<N>-<slug>` when tied to a GitHub issue, otherwise
  `hotfix/<slug>`.
- **Merges:** use `--no-ff` to preserve history.
- **Pushes:** Claude asks before every push to a remote.
- **Once CI exists:** add its check as a required status check on `main` and `develop`.
- **Never commit:** `.env` and `.env.*` (except `.env.example`), credential and key files, and build or
  game output (`.gradle/`, `build/`, `run/`).

**Remote:** https://github.com/DrJackAttack/test-minecraft-mod (public) — default branch `develop`; `main` and
`develop` protected (pull request with 1 approval (kept across new pushes), all review threads
resolved, no force-push, no deletion; admins may bypass).

## CRITICAL: Verification Before Commit Rule

**NEVER commit code changes before verification!**

A successful build (compile) does NOT equal working code. The workflow MUST be:

1. **Implement** — Make the code changes
2. **Lint** — Run `./gradlew lint`
3. **Build** — Run `./gradlew build`, which also runs the server game tests
4. **Verify** — Run `./gradlew runClient` and confirm the change in the game
5. **Commit** — ONLY after verification passed

**Why this matters:**
- Compiled code ≠ correct behavior
- A missing texture, recipe, or translation still compiles and only shows up in the game
- Game logic needs functional testing
- Committing untested code pollutes git history with potential bugs

**Verification Workflow Example:**
```bash
./gradlew build                                   # Build and run the server game tests
./gradlew runClient                               # Check the change in the game, then quit
git add <files> && git commit -m "feat: ..."      # Commit after verification
```

## Release Protocol

**Prerequisites:** Must be on `develop` branch with a clean working tree.

**Steps:**

1. **Finalize CHANGELOG** — Change `## [X.Y.Z] — UNDER DEVELOPMENT` → `## [X.Y.Z] — YYYY-MM-DD` in `CHANGELOG.md`
   - Commit: `chore: release vX.Y.Z`

2. **Merge to main**
   ```bash
   git checkout main && git pull origin main
   git merge develop --no-ff -m "Merge branch 'develop' into main for release vX.Y.Z"
   ```

3. **Tag the release** (on main)
   ```bash
   git tag -a vX.Y.Z -m "Release vX.Y.Z - Brief description"
   ```

4. **Merge back to develop**
   ```bash
   git checkout develop && git merge main --no-ff
   ```

5. **Post-release version bump** (on develop)
   - Bump the version in `gradle.properties` → next version
   - Add `## [X.Y+1.0] — UNDER DEVELOPMENT` to `CHANGELOG.md`
   - Commit: `chore: bump version for next development cycle`

6. **Push** (ASK USER FIRST)
   ```bash
   git push origin main && git push origin develop && git push origin vX.Y.Z
   ```

**Note:** GitHub Actions (`.github/workflows/build.yml`) runs on pull requests, pushes to `main` and
`develop`, and `v*` tags. It only compiles the mod and its tests (`./gradlew assemble
compileGametestJava`) and keeps the `.jar` as a download. It runs no tests, so run them locally before
a merge or release. It publishes no release.
Steps 2–6 push directly to protected `main` and `develop` through the administrator bypass. A
maintainer without admin rights opens a pull request from `develop` to `main` instead.
