package io.github.drjackattack.rubygear.test;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;

/**
 * A dedicated server in a process of its own, started from Fabric's server launcher with the files in
 * its mods folder. Only this computer can reach it.
 */
final class InstalledServer implements AutoCloseable {
	private static final int START_TIMEOUT_SECONDS = 90;
	private static final int STOP_TIMEOUT_SECONDS = 90;
	private static final int COMMAND_TIMEOUT_SECONDS = 60;
	private static final int JOIN_TIMEOUT_TICKS = 1200;

	private final Path dir;
	private final Process process;
	private final String address;
	private int commandsRun;

	private InstalledServer(Path dir, Process process, String address) {
		this.dir = dir;
		this.process = process;
		this.address = address;
	}

	/** Starts the server with a new, flat world and waits until it has finished starting. */
	static InstalledServer start(ClientGameTestContext context) {
		// Without villages: their houses and villagers would stand, by chance, where the tests put things.
		return startWithNewWorld(context, Map.of("generate-structures", "false"));
	}

	/** Starts the server with a new world. The properties are added to, or replace, the ones every server here has. */
	static InstalledServer startWithNewWorld(ClientGameTestContext context, Map<String, String> properties) {
		TestFiles.delete(folder().resolve("world"));
		return launch(context, properties);
	}

	/** Starts the server on a copy of a saved world. The saved world itself is only read. */
	static InstalledServer startWithCopyOf(ClientGameTestContext context, Path world, Map<String, String> properties) {
		TestFiles.delete(folder().resolve("world"));
		TestFiles.copy(world, folder().resolve("world"));
		return launch(context, properties);
	}

	/** Starts the server again on the world it had when it stopped. */
	static InstalledServer startAgain(ClientGameTestContext context, Map<String, String> properties) {
		StartupChecks.check(Files.exists(worldFolder().resolve("level.dat")), "The server has no world to start again");
		return launch(context, properties);
	}

	private static Path folder() {
		return Path.of(System.getProperty("rubygear.test.serverDir"));
	}

	/** The server's world on disk. Read it only while the server is stopped. */
	static Path worldFolder() {
		return folder().resolve("world");
	}

	private static InstalledServer launch(ClientGameTestContext context, Map<String, String> properties) {
		Path dir = folder();

		try {
			Files.deleteIfExists(dir.resolve("logs/latest.log"));
			int port = freePort();
			Map<String, String> all = new LinkedHashMap<>();
			all.put("server-ip", "127.0.0.1");
			all.put("server-port", Integer.toString(port));
			all.put("online-mode", "false");
			all.put("level-type", "minecraft\\:flat");
			all.put("max-players", "4");
			all.put("white-list", "false");
			all.putAll(properties);
			Files.writeString(dir.resolve("server.properties"), all.entrySet().stream()
					.map(entry -> entry.getKey() + "=" + entry.getValue() + "\n")
					.collect(Collectors.joining()));

			String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
			Process process = new ProcessBuilder(java, "-Xmx1G",
					"-cp", "launcher" + File.pathSeparator + "launcher/fabric-server-launcher.jar",
					"net.fabricmc.installer.ServerLauncher", "nogui")
					.directory(dir.toFile())
					.redirectErrorStream(true)
					.redirectOutput(dir.resolve("server-output.log").toFile())
					.start();
			// Covers a test game that is killed before it can close the server.
			Runtime.getRuntime().addShutdownHook(new Thread(process::destroyForcibly));

			InstalledServer server = new InstalledServer(dir, process, "127.0.0.1:" + port);

			try {
				server.waitForLog(context, text -> text.contains("]: Done ("), START_TIMEOUT_SECONDS,
						"finish starting");
			} catch (RuntimeException | Error e) {
				server.close();
				throw e;
			}

			return server;
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	GameLog log() {
		return new GameLog(dir);
	}

	InstalledMods mods() {
		return new InstalledMods(dir);
	}

	/** The address a game joins, as a player types it on the multiplayer screen. */
	String address() {
		return address;
	}

	/** Joins and waits until the player stands in the world and the server has reported them. */
	void join(ClientGameTestContext context) {
		String name = join(context, address);
		waitForLog(context, text -> text.contains(name + " joined the game"), 30, "report " + name + " joining");
	}

	/** Joins the server at that address, waits until the player stands in the world, and returns the player's name. */
	static String join(ClientGameTestContext context, String address) {
		startJoining(context, address);
		context.waitFor(client -> {
			StartupChecks.check(!(client.gui.screen() instanceof DisconnectedScreen),
					"The server turned the player away. See its logs/latest.log");
			return client.level != null && client.player != null && client.gui.screen() == null;
		}, JOIN_TIMEOUT_TICKS);
		return context.computeOnClient(client -> client.player.getGameProfile().name());
	}

	/** Joins from the multiplayer screen's own connection screen. Returns at once. */
	void startJoining(ClientGameTestContext context) {
		startJoining(context, address);
	}

	private static void startJoining(ClientGameTestContext context, String address) {
		context.runOnClient(client -> ConnectScreen.startConnecting(client.gui.screen(), client,
				ServerAddress.parseString(address), new ServerData("Test server", address, ServerData.Type.OTHER),
				false, null));
	}

	/** Leaves the server, waits until it has reported that, and returns to the title screen. */
	void leave(ClientGameTestContext context) {
		String name = context.computeOnClient(client -> client.player.getGameProfile().name());
		disconnect(context);
		waitForLog(context, text -> text.contains(name + " left the game"), 30, "report " + name + " leaving");
	}

	/** Leaves whichever server this game is on and returns to the title screen. */
	static void disconnect(ClientGameTestContext context) {
		context.runOnClient((Minecraft client) -> {
			client.level.disconnect(Component.literal("Disconnecting"));
			client.disconnectWithSavingScreen();
		});
		context.waitFor(client -> client.level == null);
		context.setScreen(TitleScreen::new);
	}

	/**
	 * Types a command in the server's console and returns what the console answered. Fails if the server did not
	 * understand the command.
	 */
	String run(ClientGameTestContext context, String command) {
		int before = log().text().length();
		// The console runs commands in order, so its complaint about this unknown one marks the end of the answer.
		// Unlike a chat message, it does not show on the players' screens.
		String end = "end-of-answer-" + ++commandsRun;
		type(command + "\n" + end + "\n");
		waitForLog(context, text -> text.indexOf(end, before) >= 0, COMMAND_TIMEOUT_SECONDS, "run: " + command);
		String text = log().text();
		String answer = text.substring(before, text.indexOf(end, before));
		StartupChecks.check(!answer.contains("<--[HERE]"), "The server did not understand: " + command + "\n" + answer);
		return answer;
	}

	/** Types a command in the server's console. Fails unless the answer holds the expected text. */
	void run(ClientGameTestContext context, String command, String expected) {
		String answer = run(context, command);
		StartupChecks.check(answer.contains(expected),
				"The server answered \"" + command + "\" without \"" + expected + "\":\n" + answer);
	}

	private void type(String text) {
		try {
			process.getOutputStream().write(text.getBytes(StandardCharsets.UTF_8));
			process.getOutputStream().flush();
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	/** Waits for the server's log to show something. The game keeps running, so its window still responds. */
	void waitForLog(ClientGameTestContext context, Predicate<String> condition, int timeoutSeconds, String what) {
		long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(timeoutSeconds);

		while (!condition.test(log().text())) {
			StartupChecks.check(process.isAlive(), "The server stopped before it could " + what + ". See " + dir);
			StartupChecks.check(System.nanoTime() < deadline,
					"The server did not " + what + " within " + timeoutSeconds + " seconds. See " + dir);
			context.waitTicks(4);
		}
	}

	/** Stops the server as its operator does, and waits until it has saved its world and ended without an error. */
	void stop(ClientGameTestContext context) {
		type("stop\n");
		long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(STOP_TIMEOUT_SECONDS);

		while (process.isAlive()) {
			StartupChecks.check(System.nanoTime() < deadline,
					"The server did not stop within " + STOP_TIMEOUT_SECONDS + " seconds. See " + dir);
			context.waitTicks(4);
		}

		StartupChecks.check(process.exitValue() == 0,
				"The server ended with exit code " + process.exitValue() + ". See " + dir);
		StartupChecks.check(log().text().contains("Saving worlds"), "The server did not save its world. See " + dir);
	}

	/** Ends the server's process at once, as a crash or a power cut would: it saves nothing more. */
	void kill(ClientGameTestContext context) {
		process.destroyForcibly();
		long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(STOP_TIMEOUT_SECONDS);

		while (process.isAlive()) {
			StartupChecks.check(System.nanoTime() < deadline, "The server's process did not end. See " + dir);
			context.waitTicks(4);
		}

		StartupChecks.check(!log().text().contains("Saving worlds"), "The server stopped as usual. See " + dir);
	}

	/** Ends the server, if it still runs. */
	@Override
	public void close() {
		try {
			if (process.isAlive()) {
				process.getOutputStream().write("stop\n".getBytes(StandardCharsets.UTF_8));
				process.getOutputStream().flush();
			}

			if (!process.waitFor(30, TimeUnit.SECONDS)) {
				process.destroyForcibly().waitFor();
			}
		} catch (IOException e) {
			process.destroyForcibly();
		} catch (InterruptedException e) {
			process.destroyForcibly();
			Thread.currentThread().interrupt();
		}
	}

	private static int freePort() throws IOException {
		try (ServerSocket socket = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
			return socket.getLocalPort();
		}
	}
}
