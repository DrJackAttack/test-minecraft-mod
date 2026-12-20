package io.github.drjackattack.rubygear.test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.TimeUnit;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

/**
 * Keeps two games in step: each tells the other what it has done or seen through small files in a folder both can
 * reach. They carry no game content, so what one player sees of the other still comes from the server alone.
 */
final class Signals {
	/** How long one game waits for the other. Long enough for a game drawn without a graphics card. */
	private static final int TIMEOUT_SECONDS = 120;
	private static final String FAILED = "failed";

	private final Path dir;

	Signals(Path dir) {
		this.dir = dir;
	}

	void send(String name) {
		send(name, "");
	}

	/** Sends a signal with a text. The other game sees it complete or not at all. */
	void send(String name, String text) {
		try {
			Path unfinished = dir.resolve(name + ".tmp");
			Files.writeString(unfinished, text);
			Files.move(unfinished, dir.resolve(name), StandardCopyOption.ATOMIC_MOVE);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	/** Tells the other game that this one cannot go on, and why. */
	void sendFailure(Throwable reason) {
		send(FAILED, reason.toString());
	}

	boolean has(String name) {
		return Files.exists(dir.resolve(name));
	}

	/** Waits for a signal from the other game and returns its text. This game keeps running meanwhile. */
	String await(ClientGameTestContext context, String name) {
		return await(context, name, TIMEOUT_SECONDS, () -> { });
	}

	/** As above. The step runs over and over while waiting, for example to keep an arm swinging. */
	String await(ClientGameTestContext context, String name, int timeoutSeconds, Runnable meanwhile) {
		long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(timeoutSeconds);

		while (!has(name)) {
			StartupChecks.check(!has(FAILED), "The other player's game failed: " + (has(FAILED) ? read(FAILED) : ""));
			StartupChecks.check(System.nanoTime() < deadline, "The other player's game did not report \"" + name
					+ "\" within " + timeoutSeconds + " seconds");
			meanwhile.run();
			context.waitTicks(2);
		}

		return read(name);
	}

	private String read(String name) {
		try {
			return Files.readString(dir.resolve(name));
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
