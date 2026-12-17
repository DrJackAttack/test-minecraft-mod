package io.github.drjackattack.rubygear.test;

import java.util.List;
import java.util.Set;

/** What every game and server with Ruby Gear must show in its log after it starts. */
final class StartupChecks {
	private static final Set<String> LEVELS = Set.of("DEBUG", "INFO", "WARN", "ERROR");

	private StartupChecks() {
	}

	static void listsModWithVersion(GameLog log) {
		String version = log.listedModVersion();
		check(version.matches("\\d+\\.\\d+\\.\\d+"), "Not a semantic version: " + version);
	}

	static void firstLineNamesModAndVersion(GameLog log) {
		List<GameLog.Line> lines = log.modLines();
		check(!lines.isEmpty(), "Ruby Gear wrote nothing to the log");

		GameLog.Line first = lines.getFirst();
		check(first.level().equals("INFO"), "The first line is not INFO: " + first.text());
		check(first.message().matches("^Ruby Gear v\\d+\\.\\d+\\.\\d+ starting$"),
				"The first line is not the startup line: " + first.text());
		check(first.message().equals("Ruby Gear v" + log.listedModVersion() + " starting"),
				"The startup line and the list of loaded mods disagree: " + first.text());
	}

	static void everyLineIsPlainTextWithLevel(GameLog log) {
		List<GameLog.Line> lines = log.modLines();
		check(!lines.isEmpty(), "Ruby Gear wrote nothing to the log");

		for (GameLog.Line line : lines) {
			check(LEVELS.contains(line.level()), "Unexpected level: " + line.text());
			check(line.text().chars().noneMatch(Character::isISOControl), "Not plain text: " + line.text());
		}
	}

	static void check(boolean condition, String failure) {
		if (!condition) {
			throw new AssertionError(failure);
		}
	}
}
