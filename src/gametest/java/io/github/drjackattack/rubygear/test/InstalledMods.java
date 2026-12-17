package io.github.drjackattack.rubygear.test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import java.util.zip.ZipFile;

import com.google.gson.JsonParser;

/** Looks at the files in a game's mods folder. */
final class InstalledMods {
	private final List<Path> files;

	InstalledMods(Path gameDir) {
		try (Stream<Path> entries = Files.list(gameDir.resolve("mods"))) {
			this.files = entries.sorted().toList();
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	void holdOnlyFabricApiAndRubyGear() {
		StartupChecks.check(files.size() == 2 && isFabricApi(files.get(0)) && isRubyGear(files.get(1)),
				"The mods folder should hold only Fabric API and Ruby Gear, but holds " + files);
	}

	void holdOnlyFabricApi() {
		StartupChecks.check(files.size() == 1 && isFabricApi(files.get(0)),
				"The mods folder should hold only Fabric API, but holds " + files);
	}

	/** The version inside the Ruby Gear .jar. */
	String rubyGearVersion() {
		Path jar = files.stream().filter(InstalledMods::isRubyGear).findFirst().orElseThrow();

		try (ZipFile zip = new ZipFile(jar.toFile());
				Reader reader = new InputStreamReader(
						zip.getInputStream(zip.getEntry("fabric.mod.json")), StandardCharsets.UTF_8)) {
			return JsonParser.parseReader(reader).getAsJsonObject().get("version").getAsString();
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private static boolean isFabricApi(Path file) {
		return file.getFileName().toString().matches("fabric-api-.*\\.jar");
	}

	private static boolean isRubyGear(Path file) {
		return file.getFileName().toString().matches("rubygear-.*\\.jar");
	}
}
