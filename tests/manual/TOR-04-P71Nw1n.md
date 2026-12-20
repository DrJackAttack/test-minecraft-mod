# TOR-04-P71Nw1n — operator checklist

**Requirement:** The mod shall show players on a server the ruby gear that other players hold and swing.
(`docs/requirements/04-shared-server.feature.md`, `# Verification: operator-observed`)

A person judges this. `TwoPlayersClientGameTest` (run by `./gradlew runTwoPlayersClientGameTest`) has the
friend's game check the same thing and saves screenshots to
`build/run/friendClient/screenshots/*_friend-sees-ruby_*.png`, so the result can be checked again later. The
judgment below is made in the running games.

One person can do this with two game windows on one computer.

## Given

1. In `run/server.properties`, set `online-mode=false` and `white-list=false`, and check that
   `server-ip=127.0.0.1`, so that only this computer can reach the server. (If there is no `run/` folder yet,
   start the server once; it writes the file. Accept the Minecraft EULA in `run/eula.txt` if it asks.)
2. Run `./gradlew runServer` and wait for `Done`.
3. In a second terminal run `./gradlew runClient`, and in a third `./gradlew runSecondClient` (its player is
   `Friend`). In both games: **Multiplayer → Direct Connection →** `127.0.0.1`.
4. In the server's terminal, note the first game's player name (the `joined the game` line), then type, with
   that name in place of `Miner`:

   ```
   time set day
   give Miner rubygear:ruby_sword
   give Miner rubygear:ruby_pickaxe
   give Miner rubygear:ruby_axe
   give Miner rubygear:ruby_shovel
   give Miner rubygear:ruby_hoe
   ```

5. Stand the two players a few blocks apart, facing each other.

## When

6. In the first game, hold each of the five pieces in turn (keys 1 to 5), and click the left mouse button a
   few times with each, without pointing at a block or a player.

## Then

7. In the `Friend` window, watch the other player. For each piece, note whether you see it in their hand,
   with its ruby texture (the same colour as the Ruby), moving as they swing.

**Pass:** all five pieces were seen in the other player's hand, each with its ruby texture, as it swung.

Afterwards, set `online-mode` and `white-list` back to what they were.

## Record

| Date | Observer | Result (PASS / FAIL) | Notes |
|------|----------|----------------------|-------|
| 2026-12-19 | DrJackAttack | PASS | All five pieces seen in the other player's hand, in ruby colour, moving with the swing. Two windows on one computer. |
