# Ruby Gear

> A Minecraft: Java Edition mod that adds ruby ore, a ruby gem, a ruby sword, and ruby tools.

**Status:** planning. There is nothing to install yet; the steps below describe the intended setup.

## Install

1. Install [Fabric](https://fabricmc.net/use/) for Minecraft 26.4.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) and the Ruby Gear `.jar` in your `mods` folder.

To play together, every player and the server need the same files.

## Quick Start

To run the game with the mod from source (needs JDK 25):

```bash
./gradlew runClient
```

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
