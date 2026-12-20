package io.github.drjackattack.rubygear.test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/** Deletes and copies folders. */
final class TestFiles {
	private TestFiles() {
	}

	/** Deletes a folder and everything in it. Does nothing when there is none. */
	static void delete(Path root) {
		if (!Files.exists(root)) {
			return;
		}

		try {
			List<Path> paths;

			try (Stream<Path> walk = Files.walk(root)) {
				paths = walk.sorted(Comparator.reverseOrder()).toList();
			}

			for (Path path : paths) {
				Files.delete(path);
			}
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	/** Copies a folder and everything in it to a place where there is nothing yet. */
	static void copy(Path from, Path to) {
		try {
			List<Path> paths;

			try (Stream<Path> walk = Files.walk(from)) {
				paths = walk.sorted().toList();
			}

			Files.createDirectories(to.getParent());

			for (Path path : paths) {
				Files.copy(path, to.resolve(from.relativize(path).toString()));
			}
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
