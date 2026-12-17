package io.github.drjackattack.rubygear.test;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import java.util.stream.Stream;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

/**
 * A dedicated server in a process of its own, started from Fabric's server launcher with the files in
 * its mods folder. Only this computer can reach it.
 */
final class InstalledServer implements AutoCloseable {
	private static final int START_TIMEOUT_SECONDS = 90;

	private final Path dir;
	private final Process process;
	private final String address;

	private InstalledServer(Path dir, Process process, String address) {
		this.dir = dir;
		this.process = process;
		this.address = address;
	}

	/** Starts the server with a new world and waits, with the game still running, until it has finished starting. */
	static InstalledServer start(ClientGameTestContext context) {
		Path dir = Path.of(System.getProperty("rubygear.test.serverDir"));

		try {
			deleteRecursively(dir.resolve("world"));
			Files.deleteIfExists(dir.resolve("logs/latest.log"));
			int port = freePort();
			Files.writeString(dir.resolve("server.properties"), """
					server-ip=127.0.0.1
					server-port=%d
					online-mode=false
					level-type=minecraft\\:flat
					max-players=1
					white-list=false
					""".formatted(port));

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

	/** Joins from the multiplayer screen's own connection screen. Returns at once. */
	void startJoining(ClientGameTestContext context) {
		context.runOnClient(client -> ConnectScreen.startConnecting(client.gui.screen(), client,
				ServerAddress.parseString(address), new ServerData("Test server", address, ServerData.Type.OTHER),
				false, null));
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

	private static void deleteRecursively(Path root) throws IOException {
		if (!Files.exists(root)) {
			return;
		}

		List<Path> paths;

		try (Stream<Path> walk = Files.walk(root)) {
			paths = walk.sorted(Comparator.reverseOrder()).toList();
		}

		for (Path path : paths) {
			Files.delete(path);
		}
	}
}
