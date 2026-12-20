# Ruby Gear — Design Decision Notes

> **Note:** This document records the design decisions behind the as-built system, from epics 1sFsISQ (the full
> ruby suit's light), 3WAQqIv (playing on the shared server), OvQhTkN (ruby sword and tools), 8eYMuov (ruby armor),
> VTPmirY (ruby ore and rubies) and x1PxazV (walking skeleton). Run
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
`ruby_hoe`, the armor `rubygear:ruby_helmet`, `ruby_chestplate`, `ruby_leggings`, and `ruby_boots`, and the
repair tags `rubygear:ruby_tool_materials` and `rubygear:repairs_ruby_armor`. Changing one loses that block or
item from every world that holds it.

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

## 17. Two-Player Tests Start the Friend's Game From the First

**Decision:** The first two-player game test starts the friend's game (`SecondGame`) itself, in its own folder,
with its own mods and player name. The whole run needs one Gradle worker.

**Rationale:** One Gradle worker is enough for the whole run. The friend's game output stays in its own folder
(`build/run/friendClient/`) for inspection.

## 18. The Two Games Signal Through Files

**Decision:** The two test games keep in step through small files (`Signals`), each waiting up to 120 seconds
for the other. The files carry no game content: what one player sees or holds of the other still comes only
from the server.

**Rationale:** The test checks what the server actually sends, as a friend would receive it. A test that
shared state directly would prove less.

## 19. Test Worlds Generate No Villages

**Decision:** The installed test servers turn off structure generation, so their flat worlds contain no
villages.

**Rationale:** With villages on, a player could spawn inside one, and a house or a villager could block the
crosshair. That timed out a two-player test once during epic 3WAQqIv.

## 20. Test Classes Load Without Ruby Gear

**Decision:** No static field in `src/gametest` may use the mod's classes. Test classes are loaded in runs
without Ruby Gear too.

**Rationale:** The missing-mod and make-existing-world runs load the same test classes without the mod, so the
tests must not depend on the mod's classes being present.

## 21. The Existing World Is Kept in Git and Remade on Demand

**Decision:** A world made without Ruby Gear is kept in `src/gametest/resources/existing-world/` (about 6 MB,
binary in `.gitattributes`). `./gradlew makeExistingWorld` makes it anew, and it is remade for each new
Minecraft version. The maker plays until a whole visit changes no block, because water and lava in new caves
keep flowing.

**Rationale:** Adding the mod to a saved world is tested against a real world made without it, not a fresh
one. Waiting for a quiet visit keeps the saved blocks stable, so the test can compare them block by block.

## 22. Operator-Observed Requirements Are Judged by a Person

**Decision:** A requirement marked operator-observed (TOR-02-KfFaNDK, TOR-04-P71Nw1n, TOR-05-F31gzCt) is judged
by a person with a checklist in `tests/manual/`. The two-player ones are judged in the running games. The friend's
game also saves screenshots, so the result can be checked again later. TOR-02-KfFaNDK has a recorded PASS
(2026-12-17). TOR-04-P71Nw1n has a recorded PASS (2026-12-19). TOR-05-F31gzCt has no person's result yet: its
automated two-game check in `runTwoPlayersClientGameTest` passes, but it stays unverified until a person follows
its checklist.

**Rationale:** A test can confirm a texture is loaded, but not that a ruby tool reads as ruby in a swing, or that
a ruby helmet reads as armor on another player. The checklist names the exact steps, so the judgment can be
repeated.

## 23. Ruby Armor Is One Material, With Its Own Repair Tag, and Its Worn Look Is Checked by Colour

**Decision:** The four armor pieces share one `ArmorMaterial`: netherite's defense, toughness and knockback
resistance, gold's enchantability, diamond's durability factor, all read from the game's materials. Repair uses
its own tag, `rubygear:repairs_ruby_armor`, apart from the tools' tag. Client tests check worn armor by
counting screenshot pixels by hue against a white wall.

**Rationale:** The values follow the game if it changes them. The game keeps tool and armor repair in separate
tags too. A worn texture has no single state to ask for, so the picture is the evidence that it shows.

## 24. The Suit's Light Is a Layer Added When Light Is Read

**Decision:** The full ruby suit's light is kept only in memory, computed per wearer by the game's own spreading
rules, and added by a mixin where light is read (`LightEngine.getLightValue`). The server and each player's game
compute it by themselves. No light block is placed and nothing is written into the engine's light data.

**Rationale:** The epic named two candidates. Invisible light blocks change the world: a killed server can leave
them behind, and water and plants need special care. Writing into the light engine changes no blocks, but light
data is saved with the chunks, so the suit's light would have to be kept out of the save or cleared on load.
Adding it at read time has neither problem, and because light from several sources is always the highest of
them, it equals a real glowstone's. The trial came first: the underwater case (TOR-06-ROFrTkD) and the killed
server (TOR-06-7T1Pznc) both passed.

Choices the requirements do not dictate:

1. **Blocks do not react to the suit's light.** Glowstone's light melts ice and snow, grows saplings and spreads
   grass; a suit that did so would leave changes behind (TOR-06-0bM0GDG). So `randomTick` and `canSurvive` do
   not see it. Side effect: crops do not grow by it. (26.4's mushrooms have no light check for staying put.)
   Weather still sees it: near a wearer, as near glowstone, falling snow does not settle and water does not
   freeze. That changes no block that is already there.
2. **Spectators and dead players give no light**, so a corpse with `keep_inventory` does not shine.
3. **The light is at the wearer's block position**, the one F3 shows, and spreads as from a glowstone there,
   whatever block they stand in (slab, water, soul sand).
4. **Known limit:** a mod that replaces the game's renderer and reads raw light data may not draw the light.

**For each new Minecraft version:** re-check both mixins. Confirm that everything that should see the light still
reads it through `getLightValue`, that saving and light packets still do not, and that light still spreads by the
rules `SuitLight` copies from `BlockLightEngine`.

---

## Known Issues and Deferred Work

- **The suit's light is not checked by a person.** It is checked by game tests and their screenshots, not in
  `./gradlew runClient`.
- **Three games and a server at once need memory.** The three-player run passed locally; it is unproven on
  GitHub's runner.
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
- **Owner's in-game look at ruby gear is partly done.** The in-hand look (each of the five tools, in ruby
  colour, swinging) was observed by the owner in the two-window check (TOR-04-P71Nw1n, 2026-12-19). The look
  of the ruby tools in the inventory in `./gradlew runClient` is not recorded; the client-test screenshots
  stand in for it.
- **Ruby armor is not yet seen by a person on a server.** TOR-05-F31gzCt (other players see the ruby armor a
  player wears) has no recorded result in `tests/manual/TOR-05-F31gzCt.md`. Its automated check passes. Follow the
  checklist, then record the result there.
- **Ruby armor's in-game look is not checked by hand.** The worn, inventory, and trimmed looks of the armor are
  checked by client tests and screenshots, not by a person in `./gradlew runClient`.
- **Armor enchanting test can fail at random.** The armor enchanting check is random, with the sample size and
  limit its requirement sets. From four recorded runs, a false failure is estimated at about 1 run in 100.
- **Ruby Hoe enchanting margin is small.** The Ruby Hoe enchanting check (TOR-03-3CnRvjW) was up to 4.5% below
  gold in recorded runs, close to its 5% limit.
- **Server restart test failed once.** `ServerRestartClientGameTest` failed once during the armor epic's build
  session and passed on the next run. It may recur under load.
- **CI time limit is unproven.** Whether GitHub's build fits its 30-minute limit with the two-game runs is
  unproven until the branch is pushed. At wrapup on 2026-12-19, the build, client tests and installed tests together took about 4 minutes
  locally.
- **Parallel probe runs.** During parallel runs without Ruby Gear, one game stalled for about 4 minutes before
  joining, and one crashed natively while loading textures. Neither was traced to this mod's code.
