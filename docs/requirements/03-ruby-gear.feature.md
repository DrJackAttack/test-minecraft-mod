Feature: 3.0 Ruby Sword and Tools
    As a player ready for top-tier gear
    I want ruby gear that stands level with netherite but has its own strengths and costs
    So that what I carry is a choice I made, not the only option left


# --------------------------------------------------------------------------------------------------
# Crafting
# --------------------------------------------------------------------------------------------------

Scenario: [TOR-03-kyOgeB7] The mod shall let a player craft each piece of ruby gear at a crafting table from rubies and sticks in the usual shape for that item
    Given a player at a crafting table has rubies and sticks
    When the player arranges them in the shape Minecraft uses for the diamond item of the same kind
    Then the crafting table should produce the matching item for these amounts:
        | item         | rubies | sticks |
        | Ruby Sword   | 2      | 1      |
        | Ruby Pickaxe | 3      | 2      |
        | Ruby Axe     | 3      | 2      |
        | Ruby Shovel  | 1      | 2      |
        | Ruby Hoe     | 2      | 2      |

Scenario: [TOR-03-Z7XcPOR] The mod shall unlock the recipes for all five pieces of ruby gear in the recipe book when a player first picks up a Ruby
    Given a player has never held a Ruby and has none of the ruby recipes unlocked
    When the player picks up a Ruby
    Then the recipe book should offer the recipes for the Ruby Sword, Ruby Pickaxe, Ruby Axe, Ruby Shovel, and Ruby Hoe


# --------------------------------------------------------------------------------------------------
# Power
# --------------------------------------------------------------------------------------------------

Scenario: [TOR-03-fXbGxwE] Each piece of ruby gear shall match the netherite item of the same kind in attack damage and attack speed
    Given a player holds each piece of ruby gear and then the netherite item of the same kind, all unenchanted
    When the player hits the same kind of creature with each at full strength
    Then each ruby item should do the same damage as its netherite counterpart
    And each ruby item should take as long as its netherite counterpart to be ready for the next full-strength hit

Scenario: [TOR-03-JwNxaWV] Each piece of ruby gear shall show its attack damage when the player points at it in the inventory
    Given a player has each piece of ruby gear and the netherite item of the same kind, all unenchanted
    When the player points at each item in the inventory
    Then each ruby item should show the same attack damage as its netherite counterpart

Scenario: [TOR-03-EHaFvyt] Each ruby tool shall mine as fast as the netherite tool of the same kind
    Given a player in survival mode has each ruby tool and the netherite tool of the same kind, all unenchanted
    When the player mines a block suited to that tool with each of the two
    Then both tools should take the same time to break the block

Scenario: [TOR-03-Fh98EXE] The Ruby Pickaxe shall collect every block that a netherite pickaxe can collect, including obsidian
    Given a player in survival mode has an unenchanted Ruby Pickaxe
    When the player mines each block that only drops when mined with a pickaxe, including obsidian and ancient debris
    Then each block should drop what it drops for a netherite pickaxe


# --------------------------------------------------------------------------------------------------
# Trade-offs Against Netherite
# --------------------------------------------------------------------------------------------------

Scenario: [TOR-03-3CnRvjW] Each piece of ruby gear shall take enchantments as well as the golden item of the same kind, and better than the netherite one
    Given an enchanting table with 15 bookshelves
    When each piece of ruby gear and its golden and netherite counterparts are each enchanted 1,000 times with the highest offer
    Then the average total of enchantment levels on each ruby item should be within 5% of its golden counterpart's
    And it should be higher than its netherite counterpart's

Scenario: [TOR-03-qNymktZ] Each piece of ruby gear shall last for the same number of uses as the diamond item of the same kind, fewer than the netherite one
    Given a player in survival mode has each piece of ruby gear and its diamond and netherite counterparts, all new and unenchanted
    When the player uses each item until it breaks
    Then each ruby item should break after the same number of uses as its diamond counterpart
    And its netherite counterpart should last longer

Scenario: [TOR-03-F6TacfK] The mod shall let a player repair worn ruby gear with rubies on an anvil, keeping its enchantments
    Given a player has a worn, enchanted piece of ruby gear, rubies, and enough experience
    When the player repairs the item with rubies on an anvil
    Then the item should have less wear than before
    And it should have the same enchantments as before

Scenario: [TOR-03-KCokYKS] Rubies and ruby gear shall burn up when dropped in lava
    Given a player has a Ruby and each piece of ruby gear
    When the player drops each of them in lava
    Then each item should be destroyed


# --------------------------------------------------------------------------------------------------
# Names, Looks, and the Creative Menu
# --------------------------------------------------------------------------------------------------

Scenario: [TOR-03-9PbcFtd] The mod shall show each piece of ruby gear with its own English name and its own texture
    Given the game language is English
    When the player looks at each of these in the inventory and in the hand:
        | item         |
        | Ruby Sword   |
        | Ruby Pickaxe |
        | Ruby Axe     |
        | Ruby Shovel  |
        | Ruby Hoe     |
    Then each should show the name listed above
    And each should show its own texture, not the game's missing-texture pattern

Scenario: [TOR-03-c4PYYXY] The mod shall list each piece of ruby gear in the creative menu, in the same tabs as the diamond item of the same kind
    Given a player is in a creative world
    When the player opens the creative menu
    Then each piece of ruby gear should be in every tab that holds its diamond counterpart
