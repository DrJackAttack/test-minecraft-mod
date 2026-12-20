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

The other items are `ruby_pickaxe`, `ruby_axe`, `ruby_shovel`, `ruby_hoe`, `ruby_ore`, and
`deepslate_ruby_ore`, each written after `rubygear:`.
