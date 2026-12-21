# Ruby Gear — Player Guide

Not installed yet? See [Installing Ruby Gear](installing.md).

## Finding rubies

Ruby ore is in the Overworld **below height 16**, and gets more common the deeper you dig. It is about half as
common as diamond ore. In deepslate it appears as **Deepslate Ruby Ore**.

- It only generates in areas **nobody had explored** before Ruby Gear was added.
- Mine it with a **diamond pickaxe or better**. A weaker pickaxe breaks it and you get nothing.
- One ore drops one **Ruby** and some experience. **Fortune** gives more rubies.
- **Silk Touch** gives you the ore block. A furnace or blast furnace turns it into a Ruby.

## Crafting

Picking up your first Ruby adds the recipes to your recipe book. `R` is a Ruby, `S` is a Stick.

```
Sword     Pickaxe    Axe      Shovel    Hoe
 R         R R R      R R       R        R R
 R           S        R S       S          S
 S           S          S       S          S
```

## Armor

```
Helmet    Chestplate    Leggings    Boots
R R R     R   R         R R R       R   R
R   R     R R R         R   R       R   R
          R R R         R   R
```

The helmet takes 5 rubies, the chestplate 8, the leggings 7, and the boots 4: 24 for the full set.

<figure>
  <img src="images/ruby-armor-cave.jpg" alt="A player in ruby armor on a wooden platform in a cave, in front of a lava fall">
  <figcaption>A player in ruby armor on a wooden platform in a cave, in front of a lava fall</figcaption>
</figure>

| Item | Armor | Armor toughness | Knockback resistance |
|---|---|---|---|
| Ruby Helmet | 3 | 3 | 1 |
| Ruby Chestplate | 8 | 3 | 1 |
| Ruby Leggings | 6 | 3 | 1 |
| Ruby Boots | 3 | 3 | 1 |

| Compared with | Ruby armor |
|---|---|
| Netherite | The same protection from damage and knockback |
| Diamond | Lasts just as long |
| Gold | Takes enchantments just as well |

- **Repair** ruby armor on an anvil with rubies.
- **Decorate** it with any armor trim at a smithing table, like the game's own armor.
- **It burns.** Unlike netherite, ruby armor is destroyed by fire and lava.

### The full suit's light

Wear all four pieces and you give off light level 15, which fades with distance like glowstone's.

- It moves with you, works underwater, and other players see it.
- Monsters that need darkness, zombies from a spawner too, do not appear where it shines.
- It goes out when you take any piece off. There is no other way to turn it off.
- It leaves nothing behind: it does not melt ice or snow, grow plants or crops, or spread grass.
- In cold places, falling snow does not settle and water does not freeze close to you, as near glowstone.
- Three pieces give no light, and neither does a player in spectator mode or one who has died.

## Stats

| Item | Attack damage | Attacks per second |
|---|---|---|
| Ruby Sword | 8 | 1.6 |
| Ruby Axe | 10 | 1.0 |
| Ruby Shovel | 6.5 | 1.0 |
| Ruby Pickaxe | 6 | 1.2 |
| Ruby Hoe | 1 | 4.0 |

| Compared with | Ruby gear |
|---|---|
| Netherite | The same damage, attack speed, and mining speed. The pickaxe mines everything netherite's does |
| Diamond | Lasts just as long |
| Gold | Takes enchantments just as well |

- **Repair** ruby gear on an anvil with rubies.
- **It burns.** Unlike netherite, ruby gear is destroyed by fire and lava.

## Testing commands

In a world with cheats on, or as a server operator:

```
/give @s rubygear:ruby 16
/give @s rubygear:ruby_sword
```

The other items are `ruby_pickaxe`, `ruby_axe`, `ruby_shovel`, `ruby_hoe`, `ruby_helmet`,
`ruby_chestplate`, `ruby_leggings`, `ruby_boots`, `ruby_ore`, and `deepslate_ruby_ore`, each written after
`rubygear:`.
