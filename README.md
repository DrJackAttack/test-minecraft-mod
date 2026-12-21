# Ruby Gear

A Minecraft: Java Edition mod that adds rubies and a set of ruby weapons, tools, and armor. Ruby gear hits as
hard, mines as fast, and protects as well as netherite, and you find its material by digging deep, not by
raiding the Nether.

**Version 0.1.0 (beta)** · Minecraft 26.4 · Fabric

<figure>
  <img src="docs/images/ruby-armor-meadow.jpg" alt="A player in a full set of ruby armor, holding a ruby sword, in a flower meadow">
  <figcaption>A player in a full set of ruby armor, holding a ruby sword, in a flower meadow</figcaption>
</figure>

<figure>
  <img src="docs/images/ruby-armor-cave.jpg" alt="A player in ruby armor on a wooden platform in a cave, in front of a lava fall">
  <figcaption>A player in ruby armor on a wooden platform in a cave, in front of a lava fall</figcaption>
</figure>

## Features

- **Ruby ore and deepslate ruby ore**, deep underground in the Overworld
- **Rubies**, mined with a diamond pickaxe or better, or smelted from the ore
- **Ruby Sword, Pickaxe, Axe, Shovel, and Hoe**, crafted like their diamond versions
- **Ruby Helmet, Chestplate, Leggings, and Boots**, with netherite's protection, that take armor trims
- **A full ruby suit gives off light**, as bright as glowstone, that goes where you go, works underwater,
  and keeps monsters from appearing nearby
- Works alone and on a shared server
- Safe to add to a world you already have: ore appears only in areas nobody has explored yet

## Requirements

| | Needed |
|---|---|
| Minecraft: Java Edition | 26.4 (Bedrock Edition will not work) |
| [Fabric Loader](https://fabricmc.net/use/) | 0.20.1 or newer |
| [Fabric API](https://modrinth.com/mod/fabric-api) | A build for 26.4 (tested with 0.169.4+26.4) |
| Java, for a server only | 25 or newer (the Minecraft Launcher brings its own for playing) |

## Installation

1. Install Fabric Loader for Minecraft 26.4.
2. Put the Fabric API `.jar` and `rubygear-0.1.0.jar` in your `mods` folder.
3. Start the Fabric profile in the Minecraft Launcher.

**Download:** get `rubygear-0.1.0.jar` from the [Releases page](https://github.com/DrJackAttack/test-minecraft-mod/releases), or
[build it](#building-from-source).

**Step-by-step instructions:** [Installing Ruby Gear](docs/installing.md) covers Windows, macOS, Linux,
running a server, updating, and fixing problems.

**In the game:** the [Player Guide](docs/playing.md) has where to find rubies, the recipes, and the stats.

> **Back up any world you care about before adding a mod.** This is a beta. Opening a world
> without Ruby Gear again can lose its ruby items and ore blocks for good.

## Reporting bugs

[Open an issue](https://github.com/DrJackAttack/test-minecraft-mod/issues) (you need a GitHub account), or
tell the person who invited you. See [what to include](docs/installing.md#reporting-a-problem).

## Building from source

Needs JDK 25 and [Git LFS](https://git-lfs.com). Gradle finds JDK 25 even when the default `java` is an older
version.

```bash
git lfs install
git clone https://github.com/DrJackAttack/test-minecraft-mod.git
cd test-minecraft-mod
./gradlew build       # Builds build/libs/rubygear-0.1.0.jar, checks the style, runs the server game tests
./gradlew runClient   # Starts the game with the mod
./gradlew runServer   # Starts a server with the mod (accept the Minecraft EULA in run/eula.txt first)
```

In PowerShell, write `.\gradlew` in place of `./gradlew`.

## Project documentation

- [Changelog](CHANGELOG.md)
- [Architecture](docs/architecture.md) and [Design Notes](docs/design-notes.md)
- [Requirements](docs/requirements/) (TOR requirements baseline) and the implementation plan in
  `docs/implementation-plan/`
- [CLAUDE.md](CLAUDE.md): development workflow conventions

## License

No license has been chosen yet.
