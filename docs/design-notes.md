# Ruby Gear — Design Decision Notes

> **Note:** This document records the design decisions behind the as-built system, from epics OvQhTkN
> (ruby sword and tools), VTPmirY (ruby ore and rubies) and x1PxazV (walking skeleton). Run
> `/peak-workflow:refresh-docs` after completing further epics to add their decisions.

---

These notes capture design decisions and rationale that complement the Architecture Document.

---

## 1. Fabric as the Mod Loader

**Decision:** The mod is built for Fabric, starting from Fabric's official example mod template.

**Rationale:** The owner had no loader requirement. Fabric is lightweight, has good beginner
documentation, and supports the chosen Minecraft version.

## 2. Minecraft 26.4 and Java 25

**Decision:** The mod targets Minecraft 26.4, which needs Java 25.

**Rationale:** It is the newest full release installed on the owner's computer, Fabric supports it, and
JDK 25 is already installed there. Everyone on the shared server must play on the same version.

## 3. Recorded as a Library

**Decision:** The peak-workflow project type is Library.

**Rationale:** peak-workflow has no game mod type. Library is the closest match, because the mod is code
that another program loads, with no app screens of its own. In-game appearance is checked by running the
game rather than through the UX Baseline.

## 4. Client-Only Code Kept Separate

**Decision:** Client-only code lives in the client source set, apart from shared code.

**Rationale:** The mod also runs on a dedicated server, which does not have the client classes and
crashes if shared code uses them.

## 5. Gradle Uses JDK 25 Through Its Own Setting

**Decision:** `gradle/gradle-daemon-jvm.properties` makes Gradle find and use JDK 25 by itself. `JAVA_HOME`
does not need to point at JDK 25.

**Rationale:** The owner's default `java` is version 8, which cannot run this build. Gradle finds the right
JDK without changing the machine's default.

## 6. Missing-Mod Check Runs at Login, Before Fabric's Comparison

**Decision:** The server asks each joining game a question during login (`rubygear:presence`). Any game
with the mod answers it. A game without the mod is turned away with a message that names Ruby Gear, its
version, and the next step (install it in the mods folder, next to Fabric API, then join again).

**Rationale:** Login comes before Fabric compares the two sides' blocks and items, so the player sees this
message and not Fabric's general one. The message is plain text, not a translation key, because a game
without the mod has none of the mod's translations. The check accepts any answer and does not compare
versions.

## 7. Ruby Ore Copies Diamond Ore

**Decision:** Both ruby ores use diamond ore's hardness (3.0, deepslate 4.5), experience (3 to 7), tool
rule (a diamond pickaxe or better), loot table (Fortune's `ore_drops` bonus, Silk Touch drops the block),
and smelting and blasting recipes. Their data is copied from the 26.4 game files.

**Rationale:** Players already know diamond ore. Copying its behaviour makes ruby ore predictable without a
new rule to learn. Minecraft 26.4 folder names differ from older guides (for example `worldgen/feature`),
so the game files are the reference.

## 8. Ruby Ore Generation

**Decision:** Each vein has size 8, and half of the ore exposed to air is discarded. There are 6 veins per
chunk, placed between heights −144 and 13 on a trapezoid. A vein reaches at most 1 block above its start,
so no ruby ore is at height 16 or above. In tuff and other height-specific rock, the version follows the
height (deepslate below 4). The feature is added to every Overworld biome in the underground ores step.

**Rationale:** Half as common as diamond ore, between a quarter and three quarters as many blocks (checked
in a generation test over 1,024 new chunks: 13,198 ruby ore to 24,670 diamond ore, 53%). Only newly
generated terrain is changed; existing worlds keep their terrain.

## 9. Ids Are Permanent

**Decision:** Ids are `rubygear:ruby`, `rubygear:ruby_ore`, `rubygear:deepslate_ruby_ore`, the placed
feature `rubygear:ore_ruby`, the tools `rubygear:ruby_sword`, `ruby_pickaxe`, `ruby_axe`, `ruby_shovel`,
`ruby_hoe`, and the repair tag `rubygear:ruby_tool_materials`. Changing one loses that block or item from
every world that holds it.

**Rationale:** Minecraft saves blocks and items by id in the world itself, with no database to migrate.

## 10. Ore Textures Are a Gem Overlay

**Decision:** Each ore's texture is the mod's gem drawn over the game's own `stone` or `deepslate` texture,
as two model elements.

**Rationale:** The ore looks like the rock it sits in, and is still easy to tell from redstone ore by sight
(checked by the owner in a game, with a manual checklist in `tests/manual/`). Minecraft 26.4 renders the
see-through overlay without any render-layer code.

## 11. Ruby Items Sit Beside Their Diamond Counterparts

**Decision:** In every creative tab that holds a diamond item, the matching ruby item is placed right after
it (`CreativeModeTabEvents.MODIFY_OUTPUT_ALL`), including modded tabs.

**Rationale:** Players find the ruby item where they expect the diamond one, and no tab is changed that does
not already hold diamond.

## 12. Installed Game Tests Use Real Mods Folders

**Decision:** Some game tests run the built `.jar` with Fabric API in real `mods` folders, and a dedicated
server in its own process, open only to this computer. Each test records that it finished, and the Gradle
task fails if a named test did not finish. Game-test tasks are never treated as up to date.

**Rationale:** A game that starts without running its tests also ends without an error, and a cached
"up to date" result would hide a failure. The installed runs check what a friend actually installs, which
the development game cannot show. The server is awaited with the game still running, so the window stays
responsive, with a 90-second start limit.

## 13. Mining Tests Use a Fake Player in Survival

**Decision:** Mining tests use Fabric's `FakePlayer` in survival, breaking blocks through the server's own
block-breaking path, with iron, Silk Touch, and Fortune III pickaxes.

**Rationale:** The drops and tool rules are checked as a real player would meet them, not by calling the
loot code directly.

## 14. Public Server Whitelist

**Decision:** Friends on the shared server must be on Minecraft's own whitelist. The whitelist is on by
default in a new Minecraft 26.4 server.

**Rationale:** The missing-mod check helps friends install the right files; it is not an access control.
The whitelist controls who may join.

## 15. Ruby Gear Uses the Netherite Tier With Gold and Diamond Values

**Decision:** All five ruby tools share one `ToolMaterial`: netherite's tier (`incorrect_for_netherite_tool`),
mining speed, and damage bonus; gold's enchantability; diamond's durability; repaired with the tag
`#rubygear:ruby_tool_materials`. No fire resistance is set, so the tools burn in lava like the Ruby. Each
item keeps the netherite item's own damage and speed baselines.

**Rationale:** Ruby gear should mine, hit, and enchant like the materials the owner already knows, without
new rules. Leaving out fire resistance keeps it in line with the Ruby, which also burns.

## 16. Server Tests Use a Real Player for Menus and Pickup

**Decision:** Server tests that craft, enchant, repair, pick up items, or attack use `TestPlayer`, a real
survival `ServerPlayer` joined over an in-memory connection. The ore tests still use Fabric's `FakePlayer`
for block breaking.

**Rationale:** Fabric's `FakePlayer` opens no menus and does not tick, so menus, pickup, and recipe unlocks
could not be checked through it. A real player meets the same rules a friend does.

---

## Known Issues and Deferred Work

- **GitHub Actions has not run yet.** It first runs when a pull request is opened. After its first
  successful run, make its checks required on `main` and `develop`.
- **Disconnect message can show as "Disconnected".** Minecraft's client sometimes shows its generic
  "Disconnected" instead of the server's missing-mod message, because `Connection.disconnect` closes the
  channel before it stores the reason. This happened in 1 of 5 runs during the walking skeleton. The
  missing-mod test now joins again (at most 3 tries), only in that case. It was not reproduced in 263
  further joins.
- **Minecraft logs the player's name and address on its disconnect line.** The mod's own line holds neither.
  Minecraft writes that line, not the mod.
- **Log-record check is limited to the prefix "Ruby Gear".** `GameLog.isFromMod` finds the mod's records in
  an installed game's log only by that prefix. A later record that does not start that way escapes the
  plain-text-and-level check. Revisit when the mod logs more.
- **No minimum Fabric API version.** `fabric.mod.json` accepts any Fabric API version (`"fabric-api": "*"`).
  Consider a minimum once the mod uses newer API.
- **Ore generation test is a small sample.** About 14 ores per run are judged to sit in plain stone (about
  10,000 in deepslate). That is enough to catch a mix-up, but not a fine statistic.
- **Inventory texture check is weak.** `RubyNamesAndLooksClientGameTest` checks the ore items' inventory
  texture only against the missing-texture pattern. Their own overlay is proven by the placed-block check,
  which uses the same model.
- **Re-check of the login-order decision.** The walking-skeleton handoff asked that the missing-mod check
  still run before Fabric's comparison once the mod registers blocks. With the ruby blocks and items
  registered, `./gradlew runInstalledGameTests` (including the missing-mod test, TOR-01-AffKL3E) passed in
  the ruby ore epic's implementation and again at its wrapup. Re-run it whenever an epic adds registrations.
- **Owner's in-game look at ruby gear is not done.** The owner has not yet looked at the ruby tool textures
  in `./gradlew runClient`; the client-test screenshots stand in for it.
- **Parallel probe runs.** During parallel runs without Ruby Gear, one game stalled for about 4 minutes before
  joining, and one crashed natively while loading textures. Neither was traced to this mod's code.
