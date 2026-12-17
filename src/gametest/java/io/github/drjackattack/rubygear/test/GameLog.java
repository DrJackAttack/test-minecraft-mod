package io.github.drjackattack.rubygear.test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads a game's {@code logs/latest.log} the way a person would: as text. */
final class GameLog {
	// The development game names the logger, "[12:00:00] [main/INFO] (rubygear) text".
	// An installed game does not: "[12:00:00] [main/INFO]: text".
	private static final Pattern RECORD = Pattern.compile(
			"^\\[\\d{2}:\\d{2}:\\d{2}] \\[[^]]*/(?<level>[A-Z]+)](?:: | \\((?<logger>[^)]*)\\) )(?<message>.*)$");
	private static final Pattern LISTED_MOD = Pattern.compile("^\\s+- rubygear (\\S+)$", Pattern.MULTILINE);

	private final Path file;

	GameLog(Path gameDir) {
		this.file = gameDir.resolve("logs/latest.log");
	}

	/** One line of the log. The logger is null when the game does not write it. */
	record Line(String level, String logger, String message, String text) {
	}

	String text() {
		try {
			return Files.exists(file) ? Files.readString(file, StandardCharsets.UTF_8) : "";
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	/** The version beside rubygear in the list of loaded mods. */
	String listedModVersion() {
		Matcher matcher = LISTED_MOD.matcher(text());

		if (!matcher.find()) {
			throw new AssertionError("The list of loaded mods in " + file + " has no entry for rubygear");
		}

		return matcher.group(1);
	}

	/** Every record Ruby Gear wrote, in order. Each must be plain text with a level, or this fails. */
	List<Line> modLines() {
		return text().lines().filter(GameLog::isFromMod).map(GameLog::parse).toList();
	}

	private static boolean isFromMod(String line) {
		Matcher matcher = RECORD.matcher(line);

		if (matcher.matches() && matcher.group("logger") == null) {
			return matcher.group("message").startsWith("Ruby Gear");
		}

		return line.contains("(rubygear)");
	}

	private static Line parse(String line) {
		Matcher matcher = RECORD.matcher(line);

		if (!matcher.matches()) {
			throw new AssertionError("Not a plain-text record with a level: " + line);
		}

		return new Line(matcher.group("level"), matcher.group("logger"), matcher.group("message"), line);
	}
}
