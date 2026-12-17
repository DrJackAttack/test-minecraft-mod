Feature: 2.0 Ruby Ore and Rubies
    As a player who already knows everything there is to find underground
    I want a new gem that is hard to find and clearly worth the trip
    So that mining with my friends feels like an adventure again


# --------------------------------------------------------------------------------------------------
# Finding Ruby Ore
# --------------------------------------------------------------------------------------------------

Scenario: [TOR-02-sRS82pk] The mod shall generate ruby ore underground in newly generated Overworld terrain, only below height 16
    Given a new world with Ruby Gear installed
    When at least 1,000 Overworld chunks are generated
    Then those chunks should contain ruby ore
    And no ruby ore should be at height 16 or above

Scenario: [TOR-02-JWzTeum] The mod shall make ruby ore about half as common as diamond ore, between a quarter and three quarters as many blocks
    Given a new world with Ruby Gear installed
    When at least 1,000 Overworld chunks are generated
    Then the number of ruby ore blocks in them should be between 25% and 75% of the number of diamond ore blocks

Scenario: [TOR-02-AkRqHKL] The mod shall generate ruby ore in the version that matches the surrounding rock, stone or deepslate
    Given a new world with Ruby Gear installed
    When ruby ore generates in ordinary stone and in deepslate
    Then the ore in ordinary stone should be Ruby Ore
    And the ore in deepslate should be Deepslate Ruby Ore

Scenario: [TOR-02-KfFaNDK] The mod shall make both versions of ruby ore easy to tell apart from redstone ore by sight
    # Verification: operator-observed
    Given Ruby Ore, Deepslate Ruby Ore, and both versions of redstone ore are placed side by side, lit by a torch
    When a player looks at them from a normal mining distance
    Then the player should be able to say which blocks are ruby ore without pointing at them for a name


# --------------------------------------------------------------------------------------------------
# Mining and Smelting
# --------------------------------------------------------------------------------------------------

Scenario: [TOR-02-9cH14cw] Ruby ore shall drop one Ruby and as much experience as diamond ore when mined with a diamond pickaxe or better
    Given a player in survival mode faces Ruby Ore and Deepslate Ruby Ore
    When the player mines each version with each of these unenchanted pickaxes:
        | pickaxe           |
        | Diamond Pickaxe   |
        | Netherite Pickaxe |
        | Ruby Pickaxe      |
    Then each block should drop exactly one Ruby
    And each block should give between 3 and 7 experience points

Scenario: [TOR-02-nxxCcaK] Ruby ore shall drop nothing when mined with anything less than a diamond pickaxe
    Given a player in survival mode faces Ruby Ore and Deepslate Ruby Ore
    When the player mines each version with an iron pickaxe
    Then each block should break
    And no item and no experience should drop

Scenario: [TOR-02-pjsofQF] Ruby ore shall give extra rubies with Fortune at the same rate as diamond ore gives extra diamonds
    Given a player in survival mode has a diamond pickaxe with Fortune III
    When the player mines 1,000 blocks of ruby ore and 1,000 blocks of diamond ore
    Then every block of ruby ore should drop at least one Ruby
    And the average number of rubies per block should be within 10% of the average number of diamonds per block

Scenario: [TOR-02-gEglwHz] Ruby ore shall drop the ore block itself when mined with a Silk Touch pickaxe
    Given a player in survival mode has a diamond pickaxe with Silk Touch
    When the player mines Ruby Ore and Deepslate Ruby Ore
    Then each block should drop itself
    And no Ruby and no experience should drop

Scenario: [TOR-02-P03NUzM] The mod shall let a player smelt either version of ruby ore into a Ruby in a furnace
    Given a furnace has fuel
    When the player smelts one Ruby Ore and one Deepslate Ruby Ore
    Then the furnace should produce one Ruby for each ore block


# --------------------------------------------------------------------------------------------------
# Names, Looks, and the Creative Menu
# --------------------------------------------------------------------------------------------------

Scenario: [TOR-02-UD3tbmb] The mod shall show the Ruby and both versions of ruby ore with their own English names and their own textures
    Given the game language is English
    When the player looks at each of these in the inventory, and at each ore block placed in the world:
        | item                |
        | Ruby                |
        | Ruby Ore            |
        | Deepslate Ruby Ore  |
    Then each should show the name listed above
    And each should show its own texture, not the game's missing-texture pattern

Scenario: [TOR-02-VQFBZzT] The mod shall list the Ruby and both versions of ruby ore in the creative menu, in the same tabs as their diamond counterparts
    Given a player is in a creative world
    When the player opens the creative menu
    Then the Ruby should be in every tab that holds the Diamond
    And both versions of ruby ore should be in every tab that holds diamond ore
