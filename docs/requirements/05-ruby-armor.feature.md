Feature: 5.0 Ruby Armor
    As a player who mines deep and fights hard
    I want ruby armor that protects like netherite but has its own strengths and costs
    So that I can trust what I am wearing, and be proud of the rubies that went into it


# --------------------------------------------------------------------------------------------------
# Crafting
# --------------------------------------------------------------------------------------------------

Scenario: [TOR-05-99otP9O] The mod shall let a player craft each piece of ruby armor at a crafting table from rubies in the usual shape for that piece
    Given a player at a crafting table has rubies
    When the player arranges them in the shape Minecraft uses for the diamond piece of the same kind
    Then the crafting table should produce the matching piece for these amounts:
        | piece           | rubies |
        | Ruby Helmet     | 5      |
        | Ruby Chestplate | 8      |
        | Ruby Leggings   | 7      |
        | Ruby Boots      | 4      |

Scenario: [TOR-05-gpmGIdw] The mod shall unlock the recipes for all four pieces of ruby armor in the recipe book when a player first picks up a Ruby
    Given a player has never held a Ruby and has none of the ruby armor recipes unlocked
    When the player picks up a Ruby
    Then the recipe book should offer the recipes for the Ruby Helmet, Ruby Chestplate, Ruby Leggings, and Ruby Boots


# --------------------------------------------------------------------------------------------------
# Protection
# --------------------------------------------------------------------------------------------------

Scenario: [TOR-05-GxMzsbN] Each piece of ruby armor shall protect its wearer from damage and knockback as well as the netherite piece of the same kind
    Given a player in survival mode wears a piece of ruby armor and then the netherite piece of the same kind, both unenchanted
    When the player takes the same hit while wearing each
    Then the player should lose the same amount of health in both cases
    And the player should be knocked back the same distance in both cases

Scenario: [TOR-05-aPyLOtu] Each piece of ruby armor shall show its protection values when the player points at it in the inventory
    Given a player has each piece of ruby armor and the netherite piece of the same kind, all unenchanted
    When the player points at each piece in the inventory
    Then each ruby piece should show the same armor, toughness, and knockback resistance values as its netherite counterpart


# --------------------------------------------------------------------------------------------------
# Trade-offs Against Netherite
# --------------------------------------------------------------------------------------------------

Scenario: [TOR-05-DEwkqvP] Each piece of ruby armor shall take enchantments as well as the golden piece of the same kind, and better than the netherite one
    Given an enchanting table with 15 bookshelves
    When each piece of ruby armor and its golden and netherite counterparts are each enchanted 1,000 times with the highest offer
    Then the average total of enchantment levels on each ruby piece should be within 5% of its golden counterpart's
    And it should be higher than its netherite counterpart's

Scenario: [TOR-05-EISCf7w] Each piece of ruby armor shall withstand the same amount of wear as the diamond piece of the same kind, less than the netherite one
    Given a player in survival mode has each piece of ruby armor and its diamond and netherite counterparts, all new and unenchanted
    When the player wears each piece and takes identical hits until it breaks
    Then each ruby piece should break after the same number of hits as its diamond counterpart
    And its netherite counterpart should last longer

Scenario: [TOR-05-VOaFAX2] The mod shall let a player repair damaged ruby armor with rubies on an anvil, keeping its enchantments
    Given a player has a damaged, enchanted piece of ruby armor, rubies, and enough experience
    When the player repairs the piece with rubies on an anvil
    Then the piece should have less wear than before
    And it should have the same enchantments as before

Scenario: [TOR-05-5dYbbdf] Ruby armor shall burn up when dropped in lava
    Given a player has each piece of ruby armor
    When the player drops each of them in lava
    Then each piece should be destroyed


# --------------------------------------------------------------------------------------------------
# Names, Looks, and the Creative Menu
# --------------------------------------------------------------------------------------------------

Scenario: [TOR-05-Ib7KvMZ] The mod shall show each piece of ruby armor with its own English name and its own texture, in the inventory and when worn
    Given the game language is English
    When the player looks at each of these in the inventory, and at themselves wearing it:
        | piece           |
        | Ruby Helmet     |
        | Ruby Chestplate |
        | Ruby Leggings   |
        | Ruby Boots      |
    Then each should show the name listed above in the inventory
    And each should show its own texture in both places, not the game's missing-texture pattern

Scenario: [TOR-05-ee0SfIe] The mod shall let a player decorate each piece of ruby armor with the game's armor trims at a smithing table
    Given a player at a smithing table has each piece of ruby armor, an armor trim template, and a material the game accepts for trims
    When the player applies the trim to each piece
    Then each piece should carry the chosen trim
    And the trim should show on the piece when it is worn

Scenario: [TOR-05-J2X7MMN] The mod shall list each piece of ruby armor in the creative menu, in the same tabs as the diamond piece of the same kind
    Given a player is in a creative world
    When the player opens the creative menu
    Then each piece of ruby armor should be in every tab that holds its diamond counterpart


# --------------------------------------------------------------------------------------------------
# Playing Together
# --------------------------------------------------------------------------------------------------

Scenario: [TOR-05-F31gzCt] The mod shall show players on a server the ruby armor that other players wear
    # Verification: operator-observed
    Given two players with Ruby Gear face each other on a server
    When one player puts on each piece of ruby armor in turn
    Then the other player should see that piece, with its ruby texture, on the first player
