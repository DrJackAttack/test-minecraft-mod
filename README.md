# Ruby Gear

> A Minecraft: Java Edition mod that adds ruby ore, a ruby gem, a ruby sword, and ruby tools.

**Status:** in development. The mod loads in the game and on a server, but adds no items or blocks yet.
There is no release to download; build the `.jar` from source as shown below.

## Install

1. Install [Fabric](https://fabricmc.net/use/) for Minecraft 26.4.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) and the Ruby Gear `.jar` in your `mods` folder.

To play together, every player and the server need the same files. A player without Ruby Gear is
turned away with a message that says to install it.

## Quick Start

Needs JDK 25. Gradle finds it even when the default `java` is an older version.

```bash
./gradlew build       # Build the .jar in build/libs/, check the style, and run the server game tests
./gradlew runClient   # Start the game with the mod
./gradlew runServer   # Start a server with the mod (accept the Minecraft EULA in run/eula.txt first)
```

In PowerShell, write `.\gradlew` in place of `./gradlew`.

## Documentation

- [Architecture](docs/architecture.md)
- [Design Notes](docs/design-notes.md)
- [Requirements](docs/requirements/) — TOR requirements baseline
- Implementation Plan (`docs/implementation-plan/`) — created by `/peak-workflow:plan-project`; run
  `/peak-workflow:status` for the dashboard

## Development

See [CLAUDE.md](CLAUDE.md) for the project's development workflow conventions.

## License

No license has been chosen yet.
