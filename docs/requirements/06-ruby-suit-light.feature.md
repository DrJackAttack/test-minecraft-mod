Feature: 6.0 The Full Ruby Suit's Light
    As a player exploring the dark
    I want my full ruby suit to light the way wherever I go
    So that I feel safe and sure of my footing, and my world is left exactly as I found it


# --------------------------------------------------------------------------------------------------
# Giving Light
# --------------------------------------------------------------------------------------------------

Scenario: [TOR-06-ilDRbKl] The full ruby suit shall light the area around the player who wears it at light level 15, fading with distance as glowstone's light does
    Given a player stands in a completely dark cave wearing three pieces of ruby armor
    When the player puts on the fourth piece
    Then within 1 second the light level where the player stands should be 15
    And the light level at each spot nearby should be the same as if glowstone were where the player stands

Scenario: [TOR-06-jZgZajQ] Ruby armor shall give no light while any of its four pieces is missing
    Given a player stands in a completely dark cave
    When the player wears each combination of three pieces of ruby armor in turn, with the fourth place empty or filled by netherite armor
    Then the light level where the player stands should stay 0

Scenario: [TOR-06-PSKCpRm] The full ruby suit's light shall move with the player, leaving the places they have left dark again
    Given a player wears the full ruby suit in a completely dark tunnel
    When the player walks 40 blocks along the tunnel and stops
    Then within 1 second the light level where the player stands should be 15
    And the light level where the player started should be 0

Scenario: [TOR-06-6eyylCD] The full ruby suit's light shall go out when the player takes any piece off
    Given a player wears the full ruby suit in a completely dark cave
    When the player takes off one piece, trying each of the four in turn
    Then within 1 second the light level where the player stands should be 0

Scenario: [TOR-06-ROFrTkD] The full ruby suit shall keep giving light while the player is underwater
    Given a player wears the full ruby suit beside deep water in a completely dark cave
    When the player dives until they are completely underwater
    Then the light level where the player is should be 15


# --------------------------------------------------------------------------------------------------
# Effect on the World
# --------------------------------------------------------------------------------------------------

Scenario: [TOR-06-9ke6PXw] The full ruby suit's light shall keep hostile mobs that need darkness from appearing in the area it lights
    Given zombies keep appearing around a zombie spawner in a completely dark, open cave while a player wearing three pieces of ruby armor stands beside it
    When the player puts on the fourth piece and stays there for 5 minutes
    Then no more zombies should appear around the spawner, from 1 second after the piece goes on

Scenario: [TOR-06-0bM0GDG] The full ruby suit's light shall leave nothing behind in the world when it moves on or ends
    Given a player wears the full ruby suit in a dark place that holds air, water, and plants
    When the player walks through it and then ends the light in each of these ways in turn:
        | way                         |
        | taking a piece off          |
        | dying                       |
        | going to another dimension  |
        | leaving the world or server |
    Then every block in that place should be the same as before the player arrived
    And the light level there should be 0

Scenario: [TOR-06-7T1Pznc] The full ruby suit's light shall leave nothing behind in the world after the server stops without warning
    Given a player wears the full ruby suit in a dark place on a server, and the world has been saved while the suit gives light
    When the server process is killed and the server is started again without that player
    Then every block in that place should be the same as before the player arrived
    And the light level there should be 0


# --------------------------------------------------------------------------------------------------
# Playing Together
# --------------------------------------------------------------------------------------------------

Scenario: [TOR-06-pI2j2hg] The mod shall show players on a server the light of each full ruby suit that others wear, each suit's light independent of the rest
    Given three players with Ruby Gear are near each other in a completely dark cave on a server, and two of them wear the full ruby suit
    When one of the two takes a piece off
    Then the player without a suit should see that the area around the other suit's wearer is still lit at light level 15
    And they should see only that suit's light
