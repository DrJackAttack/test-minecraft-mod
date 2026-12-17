package io.github.drjackattack.rubygear.test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import net.fabricmc.loader.api.FabricLoader;

/** Which game the tests are running in. The Gradle task that starts the game says so. */
enum TestRun {
	/** The development game: {@code runGameTest} and {@code runClientGameTest}. */
	DEVELOPMENT("development"),
	/** The built .jar and Fabric API in real mods folders. */
	INSTALLED("installed"),
	/** A player's game with Fabric API only, and an installed server. */
	MISSING_MOD("missing-mod");

	private final String id;

	TestRun(String id) {
		this.id = id;
	}

	static TestRun current() {
		String id = System.getProperty("rubygear.test.run", DEVELOPMENT.id);

		for (TestRun run : values()) {
			if (run.id.equals(id)) {
				return run;
			}
		}

		throw new IllegalStateException("Unknown rubygear.test.run: " + id);
	}

	/** Tells the Gradle task that this test ran to its end. Call it last. */
	static void recordPassed(Class<?> test) {
		Path file = FabricLoader.getInstance().getGameDir().resolve("passed-game-tests.txt");

		try {
			Files.writeString(file, test.getSimpleName() + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
