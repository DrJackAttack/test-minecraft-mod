package io.github.drjackattack.rubygear.test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Another player's game, in a process of its own: the same Minecraft and tests as this one, with its own folder
 * (and so its own mods folder), player name, and window. It runs the tests of the run it is started for.
 */
final class SecondGame implements AutoCloseable {
	private static final String MAIN_CLASS = "net.fabricmc.loader.impl.launch.knot.KnotClient";
	private static final int START_TIMEOUT_SECONDS = 300;
	private static final int STOP_TIMEOUT_SECONDS = 60;
	private static final String STARTED = "started";

	private final Path dir;
	private final Process process;
	private final Signals signals;

	private SecondGame(Path dir, Process process, Signals signals) {
		this.dir = dir;
		this.process = process;
		this.signals = signals;
	}

	/**
	 * Starts a game that plays the tests of that run, for a player of that name, who plays from gameDir and will join
	 * the server at that address.
	 */
	static SecondGame start(ClientGameTestContext context, TestRun run, Path gameDir, String playerName,
			String serverAddress) {
		new InstalledMods(gameDir).holdOnlyFabricApiAndRubyGear();
		Path signalDir = gameDir.resolve("signals");
		TestFiles.delete(signalDir);
		Signals signals = new Signals(signalDir);

		try {
			Files.createDirectories(signalDir);
			Files.deleteIfExists(gameDir.resolve("passed-game-tests.txt"));
			List<String> command = new ArrayList<>();
			command.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
			command.addAll(ManagementFactory.getRuntimeMXBean().getInputArguments());
			// For a property given twice, Java uses the last one.
			command.add("-Drubygear.test.run=" + run.id());
			command.add("-Drubygear.test.signalDir=" + signalDir.toAbsolutePath());
			command.add("-Drubygear.test.serverAddress=" + serverAddress);
			command.add("-cp");
			command.add(System.getProperty("java.class.path"));
			command.add(MAIN_CLASS);
			addGameArguments(command, gameDir, playerName);

			Process process = new ProcessBuilder(command)
					.directory(gameDir.toFile())
					.redirectErrorStream(true)
					.redirectOutput(gameDir.resolve("game-output.log").toFile())
					.start();
			Runtime.getRuntime().addShutdownHook(new Thread(process::destroyForcibly));
			SecondGame game = new SecondGame(gameDir, process, signals);

			try {
				game.await(context, STARTED, START_TIMEOUT_SECONDS, () -> { });
			} catch (RuntimeException | Error e) {
				game.close();
				throw e;
			}

			return game;
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	/** This game's own arguments, with another folder and player name. */
	private static void addGameArguments(List<String> command, Path gameDir, String playerName) {
		String[] own = FabricLoader.getInstance().getLaunchArguments(false);

		for (int i = 0; i < own.length; i++) {
			if (own[i].equals("--gameDir") || own[i].equals("--username") || own[i].equals("--uuid")) {
				i++;
			} else {
				command.add(own[i]);
			}
		}

		command.addAll(List.of("--gameDir", gameDir.toAbsolutePath().toString(), "--username", playerName));
	}

	/** In the second game: says that it has started, and returns its end of the signals. */
	static Signals signalsFromSecondGame() {
		Signals signals = new Signals(Path.of(System.getProperty("rubygear.test.signalDir")));
		signals.send(STARTED);
		return signals;
	}

	/** In the second game: the server to join. */
	static String serverAddress() {
		return System.getProperty("rubygear.test.serverAddress");
	}

	void send(String name, String text) {
		signals.send(name, text);
	}

	/** Waits until the other player's game reports something, and returns the text it sent with it. */
	String await(ClientGameTestContext context, String name) {
		return await(context, name, () -> { });
	}

	String await(ClientGameTestContext context, String name, Runnable meanwhile) {
		return await(context, name, 120, meanwhile);
	}

	private String await(ClientGameTestContext context, String name, int timeoutSeconds, Runnable meanwhile) {
		return signals.await(context, name, timeoutSeconds, () -> {
			StartupChecks.check(process.isAlive() || signals.has(name),
					"The other player's game ended before it reported \"" + name + "\". See " + dir);
			meanwhile.run();
		});
	}

	/** Waits until the other game has ended by itself, and checks that its test passed there. */
	void awaitPassed(ClientGameTestContext context, Class<?> test) {
		long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(STOP_TIMEOUT_SECONDS);

		while (process.isAlive()) {
			StartupChecks.check(System.nanoTime() < deadline,
					"The other player's game did not end within " + STOP_TIMEOUT_SECONDS + " seconds. See " + dir);
			context.waitTicks(4);
		}

		Path passed = dir.resolve("passed-game-tests.txt");

		try {
			StartupChecks.check(process.exitValue() == 0 && Files.exists(passed)
					&& Files.readAllLines(passed).contains(test.getSimpleName()),
					test.getSimpleName() + " did not run to its end in the other player's game. See " + dir);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	/** Ends the other game, if it still runs. */
	@Override
	public void close() {
		if (process.isAlive()) {
			process.destroyForcibly();

			try {
				process.waitFor(30, TimeUnit.SECONDS);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
		}
	}
}
