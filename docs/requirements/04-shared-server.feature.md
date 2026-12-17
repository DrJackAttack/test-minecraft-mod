Feature: 4.0 Playing on the Shared Server
    As a group of friends with a world we have built together
    I want rubies to work for all of us without putting that world at risk
    So that we can trust the mod with everything we have already made


# --------------------------------------------------------------------------------------------------
# Playing Together
# --------------------------------------------------------------------------------------------------

Scenario: [TOR-04-Gs69jYs] The mod shall show every nearby player on a server when another player mines ruby ore and what it drops
    Given two players with Ruby Gear are near each other on a server
    When one player mines ruby ore with a diamond pickaxe
    Then the other player should see the ore block disappear
    And the other player should see the Ruby that drops

Scenario: [TOR-04-FlFoXgz] Ruby gear shall keep its enchantments and wear when one player gives it to another
    Given a player on a server has a worn Ruby Sword that they crafted and enchanted there
    When the player drops the sword and another player picks it up
    Then the sword should have the same enchantments and the same wear as before

Scenario: [TOR-04-P71Nw1n] The mod shall show players on a server the ruby gear that other players hold and swing
    # Verification: operator-observed
    Given two players with Ruby Gear face each other on a server
    When one player holds and swings each piece of ruby gear in turn
    Then the other player should see that item, with its ruby texture, in the first player's hand as it swings

Scenario: [TOR-04-iXygDk5] Ruby gear shall do the same damage on a server as in single-player
    Given a player has an unenchanted Ruby Sword in a single-player world and on a server set to the same difficulty
    When the player hits the same kind of creature at full strength in each
    Then the damage should be the same in both

Scenario: [TOR-04-Uo10Qf9] The mod shall keep ruby items and blocks when a server is restarted and its players rejoin
    Given a player on a server has an enchanted, worn Ruby Sword in their inventory, rubies in a chest, and a placed block of Ruby Ore
    When the player leaves, the server is restarted, and the player joins again
    Then the sword should be in the player's inventory with the same enchantments and wear
    And the same number of rubies should be in the chest
    And the block of Ruby Ore should be where it was placed


# --------------------------------------------------------------------------------------------------
# Adding the Mod to an Existing World
# --------------------------------------------------------------------------------------------------

Scenario: [TOR-04-Er1a7tr] The mod shall leave everything already in an existing world unchanged when it is added
    Given a world made without Ruby Gear has explored terrain, a build, a chest with items, and a player with items
    When the world is opened on a server with Ruby Gear installed
    Then the explored terrain and the build should have the same blocks as before, with no ruby ore added
    And the chest and the player should have the same items as before

Scenario: [TOR-04-H6z1cmz] The mod shall generate ruby ore in the parts of an existing world that are explored after it is added
    Given a world made without Ruby Gear is open on a server with Ruby Gear installed
    When at least 1,000 new Overworld chunks are generated in it
    Then those chunks should contain ruby ore
