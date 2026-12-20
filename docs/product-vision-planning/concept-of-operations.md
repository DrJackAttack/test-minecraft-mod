# Ruby Gear — Concept of Operations (ConOps)

**Document Version:** 1.1
**Date:** 2026-12-19
**Status:** Draft
**Companion document:** [Product Vision & Brief](product-vision.md)

---

## 1. Purpose & Scope

This document describes how players and the person running the shared server use Ruby Gear, a Minecraft:
Java Edition mod that adds ruby ore, rubies, a ruby sword, ruby tools, and ruby armor. It covers the mod as
scoped in section 6 of the [Product Vision](product-vision.md). The out-of-scope items in section 7 are
not covered.

## 2. Current State ("As-Is")

| Current method | Limitation |
|---|---|
| Upgrade diamond gear to netherite | The only top-tier choice, and it always means a trip to the Nether |
| Mine deep in the Overworld | Nothing found there beats diamond |
| Install a large content mod | Adds far more than the group wants, and is more for everyone to set up |

Core pain points:

1. Regular players already know everything there is to find underground.
2. Top-tier gear is the same for everyone, so there is no choice to make.
3. Mods that add variety bring hundreds of items and new systems to learn.
4. Everyone on the shared server needs matching files, so each extra setup step is repeated by every
   friend.

## 3. Proposed System ("To-Be")

Ruby Gear adds one new material to the game. Ruby ore generates deep in the Overworld, is rarer than
diamond, and needs a diamond pickaxe or better. Rubies are crafted directly into a sword, pickaxe, axe,
shovel, and hoe, and into a helmet, chestplate, leggings, and boots.

Ruby is an alternative to netherite, not a step on the way to it. The two match in damage, mining
speed, and armor protection. Ruby takes enchantments better and never needs a trip to the Nether.
Netherite lasts longer and survives lava.

A player who wears all four pieces of ruby armor lights up the area around them, as brightly as glowstone.
The light moves with them, and goes out when they take any piece off.

The mod is a single `.jar` file, loaded by every player's game and by the shared server. It adds no new
screens: players use the crafting table, recipe book, enchanting table, anvil, smithing table, furnace, and
creative menu they already know.

## 4. User Roles & Profiles

| Role | Profile | Questions they bring |
|---|---|---|
| **Player** | The owner or a friend, playing alone or on the shared server; knows Minecraft well | Where are rubies? What can I make? Is it better than netherite? How do I make the armor light up? |
| **Server operator** | Whoever runs the shared server and looks after its world | Will this harm our world? What does everyone need to install? |
| **Owner, as mod maker** | Makes the mod and hands the file to the group | Which version is each person running? |

## 5. Operational Scenarios

### Scenario 1: Finding the First Ruby

**Actor:** Player
**Trigger:** The player wants something new to mine and has a diamond pickaxe.
**Goal:** Find and collect rubies.

**Steps:**

1. The player travels to terrain nobody has explored and digs down to the deepslate layers of the
   Overworld.
2. They spot Deepslate Ruby Ore, or Ruby Ore where the surrounding rock is ordinary stone. Its pinkish-red
   gems are easy to tell apart from redstone ore.
3. They mine the ore with a diamond pickaxe. One Ruby and some experience drop.
4. They pick up the Ruby, and the ruby recipes unlock in the recipe book.
5. They mine another ore with a Fortune pickaxe, which can drop more than one Ruby.
6. They mine another with a Silk Touch pickaxe, and the ore block itself drops.
7. They smelt that ore block in a furnace and get a Ruby.
8. A friend mines ruby ore with an iron pickaxe. The ore breaks and drops nothing.

**Outcome:** The player has rubies and can see what to make with them.

### Scenario 2: Crafting the Sword and Tools

**Actor:** Player
**Trigger:** The player has rubies and sticks.
**Goal:** Make top-tier gear without going to the Nether.

**Steps:**

1. The player opens a crafting table and chooses a ruby item in the recipe book, or places the pieces by
   hand in the usual shape for that item.
2. They craft a Ruby Sword from 2 rubies and 1 stick.
3. They craft a Ruby Pickaxe and a Ruby Axe, each from 3 rubies and 2 sticks.
4. They craft a Ruby Shovel from 1 ruby and 2 sticks, and a Ruby Hoe from 2 rubies and 2 sticks.
5. They point at each item in the inventory and see its name, texture, and attack damage.
6. They mine stone with the Ruby Pickaxe, and it breaks as quickly as with a netherite pickaxe.
7. They mine obsidian with the Ruby Pickaxe, and the obsidian drops.

**Outcome:** The player has the ruby sword and all four tools, made from 11 rubies.

### Scenario 3: Choosing Ruby or Netherite

**Actor:** Player
**Trigger:** The player can get both materials and wants to settle on one.
**Goal:** Pick the gear that suits how they play.

**Steps:**

1. The player points at a Ruby Sword and a netherite sword and sees the same attack damage.
2. They enchant the Ruby Sword at an enchanting table. Over several tries, ruby items tend to get better
   enchantments than netherite items do.
3. They use the Ruby Sword until it is worn. It wears out sooner than a netherite sword, after about as
   many uses as a diamond one.
4. They put the worn Ruby Sword and rubies in an anvil. The repaired sword keeps its enchantments.
5. They drop a Ruby Sword in lava, and it burns up. A netherite sword would have survived.

**Outcome:** The player chooses ruby or netherite for reasons they have seen for themselves.

### Scenario 4: Playing Together

**Actor:** Two players on the shared server
**Trigger:** Friends meet on the server to play with ruby gear.
**Goal:** Use ruby gear as a group, with everything working as it does alone.

**Steps:**

1. Both players, each with the mod installed, join the shared server.
2. One mines ruby ore. The other sees the block break and the Ruby drop.
3. One crafts and enchants a Ruby Sword, then drops it for the other to pick up. It keeps its enchantments
   and its wear.
4. Each player sees the other holding and swinging ruby gear.
5. One hits a creature with the Ruby Sword, and it does the same damage as in single-player.
6. Both players leave the server and join again. Their ruby items are still in their inventories, and
   ruby items stored in chests are still there.
7. One wears the full ruby suit in a dark cave. The other sees the ruby armor on them, and the light around
   them.

**Outcome:** The group shares ruby gear, and nothing is lost between sessions.

### Scenario 5: Installing the Mod

**Actor:** Player (a friend, on their own computer)
**Trigger:** The owner sends the friend the Ruby Gear `.jar`.
**Goal:** Be ready to play with rubies.

**Steps:**

1. The friend installs Fabric for Minecraft: Java Edition 26.4.
2. They put the Fabric API file and the Ruby Gear `.jar` in the game's `mods` folder.
3. They start Minecraft with Fabric, and it reaches the title screen.
4. They open a creative world and find the ruby items and ore blocks in the creative menu, beside similar
   items.
5. To check which version they have, they open the game log and find the line `Ruby Gear v0.1.0 starting`
   (with the version they installed).

**Outcome:** The friend can play alone or join the shared server.

### Scenario 6: Adding It to the Shared Server

**Actor:** Server operator
**Trigger:** The group agrees to add rubies to its existing world.
**Goal:** Add the mod without harming the world.

**Steps:**

1. The operator stops the server and backs up the world.
2. They put the Fabric API file and the Ruby Gear `.jar` in the server's `mods` folder.
3. They start the server and find `Ruby Gear v0.1.0 starting` (with the version they installed) in the
   server log.
4. They join and see that existing builds, chests, and items are unchanged.
5. They travel to unexplored land, dig deep, and find ruby ore.
6. A friend without the mod tries to join. They are turned away with a message, and do not enter the world.

**Outcome:** The group keeps the same world, now with rubies in newly explored areas.

### Scenario 7: Lighting the Way with Ruby Armor

**Actor:** Player
**Trigger:** The player has rubies to spare and wants armor for deep mining.
**Goal:** Be well protected, and see in the dark without placing torches.

**Steps:**

1. The player picks up a Ruby, and the ruby armor recipes unlock in the recipe book.
2. They craft a Ruby Helmet from 5 rubies, a Ruby Chestplate from 8, Ruby Leggings from 7, and Ruby Boots
   from 4 at a crafting table, in the usual shapes.
3. They point at each piece in the inventory and see its name, texture, and the same protection values as
   the netherite piece.
4. They put on three of the pieces in a dark cave. The cave stays dark.
5. They put on the fourth piece. The area around them lights up as if glowstone were where they stand:
   light level 15 at the player, fading with distance.
6. They walk through the cave. The light moves with them, and the places they leave go dark again.
7. They stay in one place for a while. Hostile mobs that need darkness do not appear in the lit area.
8. They wade into deep water, and the light stays on.
9. They take off the Ruby Helmet, and the light goes out.
10. They enchant the armor at an enchanting table, where it tends to get better enchantments than netherite
    armor does. It wears out after about as much damage as diamond armor, sooner than netherite. They repair
    a worn piece on an anvil with rubies, and it keeps its enchantments.
11. They add an armor trim to the Ruby Chestplate at a smithing table, and the trim shows on the armor.
12. They drop a piece of ruby armor in lava, and it burns up.

**Outcome:** The player has armor that rivals netherite, and explores dark places without torches.

## 6. System Interfaces & Data Flows

| Source | What it provides | Used by |
|---|---|---|
| Ruby Gear `.jar` | Items, blocks, textures, names, recipes, drops, and ore placement | Every player's game and the shared server |
| Fabric and Fabric API | Load the mod into Minecraft | Ruby Gear |
| Minecraft world save | Keeps ruby blocks, and ruby items in inventories and chests | Minecraft |
| Game log (`logs/latest.log`) | Ruby Gear's name and version at startup | Players, server operator, owner |

```
  Ruby Gear .jar                               Ruby Gear .jar
        |                                            |
        v                                            v
  Player's game  <---- shared-server play ---->  Shared server
        |                                            |
        +--> player's game log                       +--> server log
        +--> single-player world save                +--> shared world save
```

In single-player, the player's own game does both jobs and saves the world on that computer. The mod sends
nothing over the internet itself. On the shared server, Minecraft carries ruby items and blocks between
the server and the players, as it does its own.

## 7. Functional Summary

### Ruby ore and rubies

| Feature | Behavior |
|---|---|
| Ore generation | Deep in the Overworld, in newly generated terrain, rarer than diamond; stone and deepslate versions |
| Mining | Needs a diamond pickaxe or better; anything less drops nothing |
| Drops | One Ruby and experience; Fortune can give more; Silk Touch gives the ore block |
| Smelting | Ore block to Ruby |

### Ruby sword and tools

| Feature | Behavior |
|---|---|
| Items | Sword, pickaxe, axe, shovel, hoe |
| Crafting | Rubies and sticks in the usual shapes, at a crafting table |
| Damage and mining speed | Same as netherite |
| Enchanting | Better than netherite |
| Durability | About the same as diamond, lower than netherite |
| Repair | Rubies on an anvil |
| Lava | Dropped ruby items burn up |

### Ruby armor

| Feature | Behavior |
|---|---|
| Items | Helmet, chestplate, leggings, boots |
| Crafting | 5, 8, 7, and 4 rubies in the usual shapes, at a crafting table |
| Protection | Same armor, toughness, and knockback resistance as netherite |
| Enchanting | Better than netherite |
| Durability | About the same as diamond, lower than netherite |
| Repair | Rubies on an anvil |
| Trims | Accepts armor trims at a smithing table |
| Lava | Dropped ruby armor burns up |
| Full suit's light | Light level 15 at a player who wears all four pieces, fading with distance like glowstone's; moves with them; works underwater; stops when any piece comes off |
| Hostile mobs | Those that need darkness do not appear in the lit area |

### Finding and running it

| Feature | Behavior |
|---|---|
| Recipe book | Ruby recipes unlock when the player first picks up a Ruby |
| Creative menu | Ruby items and blocks appear beside similar ones |
| Names | English names for every item and block |
| Version | Name and version in the game log at startup |
| Shared server | The same `.jar` for players and server; players without the mod are turned away with a message |

## 8. Operational Constraints & Assumptions

| Constraint | Detail |
|---|---|
| Game version | Minecraft: Java Edition 26.4 only, with Fabric and Fabric API |
| Everyone matches | Every player and the shared server need the mod, in the same version |
| Existing worlds | Ruby ore appears only in areas generated after the mod is added |
| Removing the mod | Ruby items and blocks in the world are lost, so the world should be backed up first |
| Users | A small group of friends; there is no public release |
| Accounts and permissions | None of its own; the shared server's own rules apply |
| Internet | The mod never needs it; only joining the shared server does |
| Balance | Assumption: ore rarity is enough to keep directly crafted ruby gear from being too easy to get. It may need adjusting after real play |
| Full suit's light | Leaves nothing behind in the world: it is gone when the player takes a piece off, leaves, dies, or changes dimension, and after the server stops, even after a crash |
| Balance of the light | Assumption: the suit's cost of 24 rubies is enough to balance the light. It may need adjusting after real play |

## 9. Glossary

| Term | Definition |
|---|---|
| **Armor trim** | A decorative pattern added to armor at a smithing table |
| **Anvil** | A block used to repair and combine items |
| **Creative menu** | The list of every item and block, available in creative worlds |
| **Deepslate** | The dark, harder rock found in the lowest layers of the Overworld |
| **Durability** | How many uses an item has before it breaks |
| **Enchanting** | Adding magical bonuses to an item, for example at an enchanting table |
| **Experience** | Points earned by mining, fighting, and other actions, spent on enchanting and repairs |
| **Fabric** | The program that loads mods into Minecraft |
| **Fabric API** | A shared mod that Ruby Gear and many other Fabric mods need |
| **Fortune** | An enchantment that can increase what an ore drops |
| **Full ruby suit** | All four pieces of ruby armor, worn by a player at the same time |
| **Game log** | The text file where Minecraft records what it does, `logs/latest.log` |
| **`.jar`** | The single file that contains the mod |
| **Light level** | Minecraft's measure of brightness, from 0 (dark) to 15 (brightest, like glowstone) |
| **Mod** | An add-on that changes or extends Minecraft |
| **`mods` folder** | The folder where Fabric looks for mods to load |
| **Nether** | A separate, dangerous dimension; the source of netherite |
| **Netherite** | Minecraft's own top-tier material, used to upgrade diamond gear |
| **Overworld** | The main dimension, where players start |
| **Recipe book** | The in-game list of recipes a player has unlocked |
| **Redstone** | An existing red material that ruby must not be mistaken for |
| **Ruby** | The gem this mod adds; used to craft and repair ruby gear |
| **Ruby armor** | The ruby helmet, chestplate, leggings, and boots |
| **Ruby gear** | The ruby sword and the four ruby tools |
| **Ruby ore** | The block that rubies come from, in stone and deepslate versions |
| **Shared server** | The multiplayer server the group plays on |
| **Silk Touch** | An enchantment that makes a block drop itself instead of its usual contents |
| **Smithing table** | A block used to upgrade gear and add armor trims |
