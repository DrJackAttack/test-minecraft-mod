package io.github.drjackattack.rubygear.test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Given a world made without Ruby Gear (src/gametest/resources/existing-world), when it is opened on a server with Ruby
 * Gear installed, then what was explored, built, stored, and carried is unchanged, and ruby ore is in the chunks that
 * are generated from then on.
 */
// Cites TOR-04-Er1a7tr, TOR-04-H6z1cmz
public class ExistingWorldClientGameTest implements FabricClientGameTest {
	private static final Logger LOGGER = LoggerFactory.getLogger("rubygear-test");
	/** New chunks start here, in chunks from the centre of the world. The explored part ends well before. */
	private static final int NEW_AREA = 200;
	/** 32 by 32 new chunks: at least the 1,000 the requirement names. Made in squares of 8 by 8. */
	private static final int NEW_CHUNKS_ACROSS = 32;
	private static final int SQUARE = 8;

	@Override
	public void runTest(ClientGameTestContext context) {
		if (TestRun.current() != TestRun.EXISTING_WORLD) {
			return;
		}

		new InstalledMods(FabricLoader.getInstance().getGameDir()).holdOnlyFabricApiAndRubyGear();
		ExistingWorld.isPlayedByItsPlayer(context);
		Path resources = Path.of(System.getProperty("rubygear.test.existingWorld"));
		Path world = resources.resolve("world");

		// Given: a world without any trace of Ruby Gear.
		SavedWorld original = ExistingWorld.copyToRead(world, "original");
		List<Path> mentions = original.filesThatMentionRubyGear();
		StartupChecks.check(mentions.isEmpty(), "The world made without Ruby Gear mentions it: " + mentions);
		Map<Long, SavedWorld.Chunk> before = original.fullOverworldChunks();
		StartupChecks.check(before.size() >= 100, "The world has only " + before.size() + " explored chunks");
		int house = before.values().stream().mapToInt(chunk -> chunk.count(name -> name.contains("oak_planks"))).sum();
		StartupChecks.check(house > 100, "The world has no house");

		leavesExploredPartUnchanged(context, world, readItems(resources), before);
		putsRubyOreInNewPart(context, before);
		TestRun.recordPassed(getClass());
	}

	/** TOR-04-Er1a7tr */
	private static void leavesExploredPartUnchanged(ClientGameTestContext context, Path world, List<String> items,
			Map<Long, SavedWorld.Chunk> before) {
		try (InstalledServer server = InstalledServer.startWithCopyOf(context, world, ExistingWorld.SERVER)) {
			server.mods().holdOnlyFabricApiAndRubyGear();
			server.join(context);
			context.waitTicks(40);
			context.takeScreenshot("house-with-ruby-gear");
			List<String> now = ExistingWorld.items(context);
			StartupChecks.check(now.equals(items), "The player and chest held " + items + " and now hold " + now);
			ExistingWorld.tour(context, server);
			server.leave(context);
			server.stop(context);
		}

		Map<Long, SavedWorld.Chunk> after =
				ExistingWorld.copyToRead(InstalledServer.worldFolder(), "with-ruby-gear").fullOverworldChunks();
		List<String> changed = ExistingWorld.changedBlocks(before, after);
		StartupChecks.check(changed.isEmpty(), "Blocks changed: " + ExistingWorld.some(changed));
		int ruby = before.keySet().stream().mapToInt(pos -> after.get(pos).count(SavedWorld::isRubyOre)).sum();
		StartupChecks.check(ruby == 0, ruby + " ruby ore blocks are in the explored part");
		LOGGER.info("Compared {} explored chunks: no block changed", before.size());
	}

	/** TOR-04-H6z1cmz: goes on in the same world. */
	private static void putsRubyOreInNewPart(ClientGameTestContext context, Map<Long, SavedWorld.Chunk> before) {
		try (InstalledServer server = InstalledServer.startAgain(context, ExistingWorld.SERVER)) {
			for (int x = NEW_AREA; x < NEW_AREA + NEW_CHUNKS_ACROSS; x += SQUARE) {
				for (int z = NEW_AREA; z < NEW_AREA + NEW_CHUNKS_ACROSS; z += SQUARE) {
					// The command counts in blocks. It generates each chunk in full before it answers.
					String square = x * 16 + " " + z * 16 + " "
							+ ((x + SQUARE) * 16 - 1) + " " + ((z + SQUARE) * 16 - 1);
					server.run(context, "forceload add " + square, "Marked " + SQUARE * SQUARE + " chunks");
					server.run(context, "forceload remove " + square, "Unmarked " + SQUARE * SQUARE + " chunks");
				}
			}

			server.stop(context);
		}

		Map<Long, SavedWorld.Chunk> now =
				ExistingWorld.copyToRead(InstalledServer.worldFolder(), "with-new-chunks").fullOverworldChunks();
		now.keySet().removeAll(before.keySet());
		now.values().removeIf(chunk -> chunk.pos().x() < NEW_AREA || chunk.pos().z() < NEW_AREA);
		StartupChecks.check(now.size() >= 1000, "Only " + now.size() + " new chunks were generated");
		int ruby = now.values().stream().mapToInt(chunk -> chunk.count(SavedWorld::isRubyOre)).sum();
		LOGGER.info("{} new chunks hold {} ruby ore blocks", now.size(), ruby);
		StartupChecks.check(ruby > 0, "No ruby ore in " + now.size() + " new chunks");
	}

	private static List<String> readItems(Path resources) {
		try {
			return Files.readAllLines(resources.resolve(ExistingWorldMaker.ITEMS_FILE));
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
