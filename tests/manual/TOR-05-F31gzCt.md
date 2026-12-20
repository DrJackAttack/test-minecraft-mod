# TOR-05-F31gzCt — operator checklist

**Requirement:** The mod shall show players on a server the ruby armor that other players wear.
(`docs/requirements/05-ruby-armor.feature.md`, `# Verification: operator-observed`)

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
   give Miner rubygear:ruby_helmet
   give Miner rubygear:ruby_chestplate
   give Miner rubygear:ruby_leggings
   give Miner rubygear:ruby_boots
   ```

5. Stand the two players a few blocks apart, facing each other.

## When

6. In the first game, hold each of the four pieces in turn (keys 1 to 4) and click the right mouse button, so
   that the player puts it on. Pause after each piece.

## Then

7. In the `Friend` window, watch the other player. For each piece, note whether you see it on them, on the
   right part of the body (head, chest, legs, feet), with its ruby texture (the same colour as the Ruby).

**Pass:** all four pieces were seen on the other player, each with its ruby texture.

Afterwards, set `online-mode` and `white-list` back to what they were.

## Record

| Date | Observer | Result (PASS / FAIL) | Notes |
|------|----------|----------------------|-------|
