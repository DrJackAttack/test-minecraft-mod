# Installing Ruby Gear

For Minecraft: Java Edition **26.4** with the official Minecraft Launcher. Everyone who plays together needs
the same Minecraft version and the same Ruby Gear `.jar`.

- [Play on your own computer](#play-on-your-own-computer)
- [Join a shared server](#join-a-shared-server)
- [Run a server](#run-a-server)
- [Updating and removing](#updating-and-removing)
- [Troubleshooting](#troubleshooting)
- [Reporting a problem](#reporting-a-problem)

## What you need

- **Fabric Loader**, from [fabricmc.net/use](https://fabricmc.net/use/)
- **Fabric API** for 26.4, from [modrinth.com/mod/fabric-api](https://modrinth.com/mod/fabric-api)
- **Ruby Gear**, `rubygear-0.1.0.jar`, from the
  [Releases page](https://github.com/DrJackAttack/test-minecraft-mod/releases) (not the "Source code" downloads)

## Play on your own computer

Run Minecraft 26.4 once from the launcher first, then close both the game and the launcher.

### 1. Install Fabric Loader

**Windows**

1. On [fabricmc.net/use](https://fabricmc.net/use/), click **Download for Windows**.
2. Run the installer. You do not need to install Java for it.
3. Choose Minecraft **26.4**, keep **Create Profile** checked, and click **Install**.

**macOS**

1. On [fabricmc.net/use](https://fabricmc.net/use/), click **Download installer (Universal/.JAR)**.
2. Open the file. You may need to install Java first. If macOS blocks it, go to
   **System Settings → Privacy & Security** and click **Open Anyway**.
3. Choose Minecraft **26.4**, keep **Create Profile** checked, and click **Install**.

**Linux**

1. On [fabricmc.net/use](https://fabricmc.net/use/), click **Download installer (Universal/.JAR)**.
2. Run `java -jar` followed by the name of the file you downloaded.
3. Choose Minecraft **26.4**, keep **Create Profile** checked, and click **Install**.

### 2. Add the two mod files

Put the Fabric API `.jar` and `rubygear-0.1.0.jar` in your `mods` folder. Create the folder if it is not there.

| System | `mods` folder |
|---|---|
| Windows | `%appdata%\.minecraft\mods` (paste this into the File Explorer address bar) |
| macOS | `~/Library/Application Support/minecraft/mods` |
| Linux | `~/.minecraft/mods` |

If you already have mods for another Minecraft version in that folder, move them out first.

### 3. Play

Open the Minecraft Launcher, choose the **Fabric** profile next to the Play button, and click **Play**.

**Check that it worked:** open the creative menu in a creative world. A Ruby sits next to the Diamond. In
survival, you can look for `Ruby Gear v0.1.0 starting` in `logs/latest.log` in your `.minecraft` folder.

## Join a shared server

1. Do all the steps above, with the same Ruby Gear version as the server.
2. In the game, choose **Multiplayer → Add Server**, and enter the address the server's owner gave you.
3. If the server has a whitelist, give the owner your exact Minecraft name first.

## Run a server

You need **Java 25 or newer** on the computer that runs the server, for example from
[Adoptium](https://adoptium.net/). `java -version` shows which version you have.

1. **Back up the world** if you are adding Ruby Gear to an existing server: stop the server and copy its
   folder.
2. For a new server, open [fabricmc.net/use/server](https://fabricmc.net/use/server/), choose Minecraft
   **26.4**, and download the server launcher `.jar` into an empty folder.
3. In that folder, start it with the command shown on the download page. It looks like this:

   ```bash
   java -Xmx2G -jar fabric-server-launcher.jar nogui
   ```

   Use the name of the file you downloaded.
4. The first start stops and asks you to accept the
   [Minecraft EULA](https://aka.ms/MinecraftEULA). If you agree, set `eula=true` in `eula.txt`.
5. Put the Fabric API `.jar` and `rubygear-0.1.0.jar` in the server's `mods` folder.
6. Start the server again. The log shows `Ruby Gear v0.1.0 starting`.

**Let only your friends in.** Set `white-list=true` in `server.properties`, then type
`whitelist add <name>` in the server's console for each player. Leave `online-mode=true`.

**Letting friends connect.**

- On the same home network, they use the server computer's local IP address.
- Over the internet, forward TCP port **25565** on your router to the server computer and give friends your
  public IP address. Only share it with people you trust.
- If you cannot forward a port, use a Minecraft hosting service that supports Fabric mods, and upload the two
  `.jar` files there.

## Updating and removing

**Updating:** replace the old Ruby Gear `.jar` with the new one. Do not keep both. Update the server and every
player at the same time.

**Removing:** opening a world without Ruby Gear can **lose its ruby items and ruby ore blocks for good**.
Back up first.

## Troubleshooting

| What you see | What to do |
|---|---|
| `Ruby Gear is missing from your game...` when joining | Put Ruby Gear and Fabric API in your `mods` folder, and start the **Fabric** profile |
| The game starts but there are no rubies | You started the normal profile, or the files are in the wrong folder |
| The game stops at startup and names a missing or wrong-version mod | Get the Fabric API build for 26.4, and check that Fabric Loader is 0.20.1 or newer |
| A server will not start and mentions Java | Install Java 25 or newer and start the server with it |
| No ruby ore anywhere | It only appears in areas generated after the mod was added. Travel to unexplored land and dig deep |
| You cannot join and the address is right | Check the whitelist, the port forwarding, and the server computer's firewall |

For problems installing Fabric itself, see [Fabric's player guide](https://docs.fabricmc.net/players/installing-fabric).

## Reporting a problem

[Open an issue](https://github.com/DrJackAttack/test-minecraft-mod/issues) or tell the person who invited
you. Include:

- What you did, what you expected, and what happened
- Alone or on a server
- Your Minecraft, Fabric Loader, Fabric API, and Ruby Gear versions
- `logs/latest.log` from your `.minecraft` folder (or the server folder), and the file in `crash-reports/` if
  the game crashed. Issues are public and logs can contain your player name and computer user name, so check
  before attaching one.
