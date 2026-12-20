# Ruby Gear — Product Vision & Brief

**Document Version:** 1.1
**Date:** 2026-12-19
**Status:** Draft
**Companion document:** [Concept of Operations](concept-of-operations.md)

---

## 1. Product Name

**Ruby Gear**: *A new gem to find, mine, and fight with.*

## 2. Problem Statement

Minecraft's gear follows a path that regular players know by heart: stone, iron, diamond, netherite.
After a few worlds, there is little new to look for underground and little surprise in what you craft.

The owner and their friends want a fresh reason to go mining together, without changing what they
already like about the game. Large mods can add this, but they bring hundreds of items, new systems to
learn, and more to set up for everyone on a shared server.

Current pain points:

- **Mining loses its excitement.** Everyone knows what is down there.
- **There is only one kind of top-tier gear.** Everyone ends up with the same netherite set.
- **Big content mods add too much.** The group wants one new thing, not hundreds.
- **Setup is a shared burden.** On a shared server everyone needs matching files, so a complicated mod
  costs the whole group time.

## 3. Target Users

| Group | Primary needs |
|---|---|
| **The owner** (makes the mod and plays it) | Add their own idea to the game and see it work; keep it small enough to finish |
| **Friends who play** | Find, craft, and use ruby gear without reading a manual; install it easily |
| **Whoever runs the shared server** | Add the mod without breaking the existing world; know which version everyone needs |

## 4. Vision Statement

Ruby Gear gives a group of friends one new thing worth digging for. Rubies turn up deep underground,
and become a sword, tools, and armor that rival netherite and look and work as if they had always been
part of Minecraft. A full suit of ruby armor lights the way through the dark. The mod stays
small, installs with a single extra file alongside Fabric, and works the same alone or on a shared server.

## 5. Goals & Success Criteria (MVP)

| # | Goal | Success criterion |
|---|---|---|
| G1 | Rubies are a late-game prize | Ruby ore generates deep underground in new terrain, is rarer than diamond, and needs a diamond pickaxe or better |
| G2 | Ruby is a true alternative to netherite | The ruby sword and tools match netherite in damage and mining speed, and ruby armor matches it in protection |
| G3 | Choosing between them is a real decision | Ruby takes enchantments better, while netherite lasts longer and survives lava |
| G4 | It feels like part of Minecraft | Every ruby item and block has its own name, texture, and creative menu spot, and the recipes appear in the recipe book |
| G5 | It works with friends | Players on the shared server can mine, craft, trade, and fight with ruby gear and ruby armor, and see each other holding and wearing it |
| G6 | It is easy to install | With Fabric and Fabric API in place, adding one `.jar` file is the only step |
| G7 | It is safe to add to an existing world | Existing builds and items are unchanged, and ruby ore appears in newly explored areas |
| G8 | A full ruby suit lights the player's way | While a player wears all four pieces, they give off light level 15, Minecraft's brightest, and it lights the area around them |

## 6. MVP Scope Summary

### Ruby ore and rubies

- Ruby ore in stone and deepslate versions, generating deep underground in the Overworld.
- The ore needs a diamond pickaxe or better. Mined with anything less, it drops nothing.
- The ore drops one ruby and some experience. Fortune can give more rubies, and Silk Touch gives the
  ore block instead.
- The ore block can be smelted into a ruby.

### Ruby sword and tools

- A sword, pickaxe, axe, shovel, and hoe, crafted directly from rubies and sticks in the usual shapes.
- The same damage and mining speed as netherite.
- Better results from enchanting than netherite.
- Durability about the same as diamond, which is lower than netherite.
- Repaired on an anvil with rubies.
- The ruby pickaxe mines everything a netherite pickaxe can, including obsidian.
- Dropped in lava, ruby items burn up.

### Ruby armor

- A helmet, chestplate, leggings, and boots, crafted directly from rubies in the usual shapes: 5, 8, 7, and
  4 rubies, 24 in all.
- The same protection as netherite: armor, toughness, and knockback resistance.
- Better results from enchanting than netherite.
- Durability about the same as diamond, which is lower than netherite.
- Repaired on an anvil with rubies.
- Decorated with armor trims at a smithing table, like the game's other armor.
- Dropped in lava, ruby armor burns up.

### The full suit's light

- While a player wears all four pieces, they give off light level 15, as bright as glowstone, and it
  fades with distance in the same way. With any piece missing, there is no light.
- The light moves with the player, works underwater, and leaves nothing behind in the world.
- It acts like any other light in the game: hostile mobs that need darkness do not appear in the lit area.
- Other players on the shared server see it too.

### Cross-cutting Concerns

- Everything works the same in single-player and on a shared server.
- Every item and block has an English name.
- The mod's name and version appear in the game log at startup, on players' computers and on the server.

## 7. Out of Scope for MVP

- Ruby spear
- A ruby storage block
- Special powers other than the full suit's light, such as a sword that sets enemies on fire
- Powers for single pieces of ruby armor
- A way to turn the full suit's light off while wearing it
- Light from ruby armor on armor stands or mobs
- Ruby as a material for armor trims
- Rubies in village trades or treasure chests
- New creatures, dimensions, or structures
- Settings to adjust ore rarity or gear strength
- Adding ore to areas that have already been explored
- Other Minecraft versions, other mod loaders, and Bedrock Edition
- Languages other than English

## 8. Key Business Scenarios

The [Concept of Operations](concept-of-operations.md), section 5, gives the steps for each scenario under
the same number.

**Scenario 1: Finding the first ruby.** A player with a diamond pickaxe wants something new to find. They
dig deep in unexplored Overworld terrain, spot ruby ore, and mine it. They come away with rubies and
know what they can make.

**Scenario 2: Crafting the sword and tools.** A player has rubies and sticks and wants top-tier gear
without a trip to the Nether. They craft the items at a crafting table. They leave with a ruby sword and
tools that match netherite in damage and speed.

**Scenario 3: Choosing ruby or netherite.** A player who could have either material wants the one that
suits them. They compare damage, enchant and repair the ruby sword, and learn that it burns in lava. They
choose based on real differences.

**Scenario 4: Playing together.** Friends join the shared server to play with ruby gear as a group. They
mine, trade, and fight with it in front of each other, then leave and come back. Ruby gear works the same
as it does alone, and nothing is lost.

**Scenario 5: Installing the mod.** A friend has been told about the mod and wants to play. They install
Fabric, add two files to a folder, and start the game. They are ready to play alone or join the server.

**Scenario 6: Adding it to the shared server.** Whoever runs the server wants rubies in the group's
existing world. They back up the world, add the files, and restart. The group keeps the same world, now
with rubies in unexplored areas.

**Scenario 7: Lighting the way with ruby armor.** A player with plenty of rubies wants armor for deep
mining. They craft the four pieces and put them on, and the dark cave around them lights up. They come away
as well protected as in netherite, and explore without placing torches.

## 9. Design Direction

- **Blend in.** Textures use Minecraft's own pixel-art style and 16×16 size, so ruby looks at home next to
  the normal items.
- **A clear color.** Ruby is a deep pinkish red. The ore and the gem are easy to tell apart from redstone.
- **Familiar shapes.** Tools keep the game's usual outlines, with ruby heads and wooden handles. Armor keeps
  the usual armor outlines, in ruby's color.
- **The armor itself looks normal.** The full suit lights the area around the player; the armor has no shine
  of its own.
- **Plain names.** Names follow the game's pattern: Ruby, Ruby Ore, Deepslate Ruby Ore, Ruby Sword, Ruby
  Pickaxe, Ruby Axe, Ruby Shovel, Ruby Hoe, Ruby Helmet, Ruby Chestplate, Ruby Leggings, Ruby Boots.
- **No manual needed.** Recipes unlock in the recipe book, and items sit beside similar ones in the
  creative menu.

## 10. Data Strategy

- **Where data lives:** Minecraft saves ruby items and blocks inside the world. The mod has no database,
  settings file, or online connection.
- **What ships with the mod:** recipes, drops, and ore placement are inside the `.jar`.
- **Privacy:** the mod collects nothing about players.
- **Lasting names:** the internal name `rubygear` stays fixed once a world uses it, because changing it
  would lose the ruby items and blocks in that world.
- **The full suit's light:** never kept in the world. It exists only while a player wears the suit.
- **Background work:** while a player wears the full suit, the mod keeps the light with them. Ore is placed
  when Minecraft generates new terrain.

## 11. Backlog / Future Vision

- Ruby spear
- Ruby storage block
- A special power for the ruby sword or tools
- A way to turn the full suit's light off
- Ruby as a material for armor trims
- Rubies in treasure chests and village trades
- Settings for ore rarity and gear strength
- Support for newer Minecraft versions
- A public release for other players
- More languages
