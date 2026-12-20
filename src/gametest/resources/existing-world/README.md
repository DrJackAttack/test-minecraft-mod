# A world made without Ruby Gear

`ExistingWorldClientGameTest` (TOR-04-Er1a7tr, TOR-04-H6z1cmz) adds Ruby Gear to this world and checks what
happens to it. The test works on a copy. Do not open this folder in a game: the game would change it.

The files in `world/` are kept in [Git LFS](https://git-lfs.com). Install it before cloning, or run
`git lfs install` and then `git lfs pull` in an existing clone. Without it the files are small text
placeholders, and the test fails.

## How it was made

```bash
./gradlew makeExistingWorld
```

A game and a server with Fabric API and **without** Ruby Gear, in Minecraft 26.4:

- A new normal world with the seed `ruby friends`.
- One player, `Explorer`. The server has no accounts, so the name is the player.
- Random block changes are off in the world's own game rules (growth, fire, weather, mobs), and it is
  always day, so that any difference found later is a real one.
- The player builds a small house (an invisible marker entity, tagged `home`, remembers where), explores
  around it, and leaves with items in a chest and in the inventory. `items.txt` lists them as the player saw
  them.
- The player comes back until a whole visit changes no block, so water and lava have come to rest.

The task replaces `world/` and `items.txt`. It is not part of any check: run it only to make the world anew,
for example for a new Minecraft version, and commit what it wrote.
