# TOR-02-KfFaNDK — operator checklist

**Requirement:** The mod shall make both versions of ruby ore easy to tell apart from redstone ore by sight.
(`docs/requirements/02-ruby-ore.feature.md`, `# Verification: operator-observed`)

A person judges this; no test can. `RubyOreLooksClientGameTest` (run by `./gradlew runClientGameTest`) sets
up the same scene and saves a screenshot to
`build/run/clientGameTest/screenshots/*_ruby-and-redstone-ore-by-torchlight.png`, so the result can be
checked again later. The judgment below is made in the running game.

## Given

1. Run `./gradlew runClient`, and create a new **Creative** world (any type; Superflat is easiest).
2. In chat, run `/time set midnight` so that only the torch lights the blocks, as underground.
3. Place, in one row with one block of space between each:
   Redstone Ore, Ruby Ore, Deepslate Redstone Ore, Deepslate Ruby Ore.
   (`/give @s rubygear:ruby_ore`, `/give @s rubygear:deepslate_ruby_ore`, `/give @s redstone_ore`,
   `/give @s deepslate_redstone_ore`, `/give @s torch`.)
4. Place a torch on the ground just in front of the middle of the row.

## When

5. Step back about three blocks (a normal mining distance) and look at the row. Do not point the
   crosshair at a block to read its name, and do not open the F3 screen.

## Then

6. Say which blocks are ruby ore, then check against the names (point at each block, or open F3).

**Pass:** both ruby ore blocks were named correctly, and neither redstone ore block was called ruby ore.

## Record

| Date | Observer | Result (PASS / FAIL) | Notes |
|------|----------|----------------------|-------|
| 2026-12-17 | DrJackAttack | PASS | Wrapup of epic VTPmirY, in `./gradlew runClient`: easy to tell apart |
