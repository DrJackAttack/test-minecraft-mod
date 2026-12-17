Feature: 1.0 Installing and Starting the Mod
    As a friend joining the group's Minecraft world
    I want the mod to load from a single file and tell me plainly what is running or what is missing
    So that I spend the evening playing, not working out why my game does not match everyone else's


# --------------------------------------------------------------------------------------------------
# Tool Hygiene & Operability
# --------------------------------------------------------------------------------------------------

Scenario: [TOR-01-lET7fvV] The mod shall report its semantic version to Fabric Loader under the mod id rubygear, so that the list of loaded mods in the game log shows it
    Given Minecraft 26.4 is installed with Fabric, Fabric API, and the Ruby Gear .jar
    When the game is started
    Then the list of loaded mods in logs/latest.log should contain an entry for "rubygear" with a version matching /\d+\.\d+\.\d+/
    And that version should be the version of the installed .jar

Scenario: [TOR-01-8lrPLaS] The mod shall write its name and semantic version at INFO level as its first line in the game log when Minecraft loads it
    Given Minecraft 26.4 is installed with Fabric, Fabric API, and the Ruby Gear .jar
    When the game is started
    Then the first record the mod writes to logs/latest.log should be an INFO record whose message matches /^Ruby Gear v\d+\.\d+\.\d+ starting$/

Scenario: [TOR-01-jhd532h] The mod shall write its log records to Minecraft's own log as human-readable plain text, each with its level
    Given Minecraft 26.4 is installed with Fabric, Fabric API, and the Ruby Gear .jar
    When the game is started
    Then every record the mod writes should be in logs/latest.log as plain text
    And each of those records should carry one of the levels DEBUG, INFO, WARN, or ERROR

Scenario: [TOR-01-AffKL3E] The mod shall turn away a player who joins a server without Ruby Gear, with a message that names the missing mod and says what to do next
    Given a server is running with Ruby Gear installed
    And a player's game has Fabric and Fabric API but not Ruby Gear
    When the player tries to join the server
    Then the player should not enter the world
    And the message the player sees should say that Ruby Gear is missing
    And the message should tell the player to install Ruby Gear


# --------------------------------------------------------------------------------------------------
# Starting the Game and the Server
# --------------------------------------------------------------------------------------------------

Scenario: [TOR-01-6y7q2lC] The mod shall load into the game with no setup beyond placing its .jar beside Fabric API in the mods folder
    Given Minecraft 26.4 is installed with Fabric
    And the mods folder holds only Fabric API and the Ruby Gear .jar
    When the player starts the game
    Then the game should reach the title screen
    And the player should be able to create and enter a new world

Scenario: [TOR-01-mSGTOkz] The mod shall load on a dedicated server with no setup beyond placing its .jar beside Fabric API in the mods folder
    Given a dedicated Minecraft 26.4 server is installed with Fabric
    And its mods folder holds only Fabric API and the Ruby Gear .jar
    When the operator starts the server
    Then the server should finish starting
    And a player with the same files should be able to join it
