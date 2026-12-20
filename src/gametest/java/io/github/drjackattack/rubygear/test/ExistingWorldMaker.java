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
 * Not a test, but the maker of a test's world: {@code ./gradlew makeExistingWorld} runs this to make the world without
 * Ruby Gear that {@link ExistingWorldClientGameTest} (TOR-04-Er1a7tr, TOR-04-H6z1cmz) uses. A player joins a server
 * with Fabric API only, explores, builds a house, and leaves with items in a chest and in the inventory.
 */
public class ExistingWorldMaker implements FabricClientGameTest {
	/** The items in the world, as the player saw them without Ruby Gear. */
	static final String ITEMS_FILE = "items.txt";
	private static final Logger LOGGER = LoggerFactory.getLogger("rubygear-test");
	private static final int MOST_VISITS = 8;

	@Override
	public void runTest(ClientGameTestContext context) {
		if (TestRun.current() != TestRun.MAKE_EXISTING_WORLD) {
			return;
		}

		Path gameDir = FabricLoader.getInstance().getGameDir();
		new InstalledMods(gameDir).holdOnlyFabricApi();
		StartupChecks.check(!FabricLoader.getInstance().isModLoaded("rubygear"), "This game has Ruby Gear");
		ExistingWorld.isPlayedByItsPlayer(context);
		List<String> items;

		try (InstalledServer server = InstalledServer.startWithNewWorld(context, ExistingWorld.SERVER)) {
			server.mods().holdOnlyFabricApi();
			stopRandomChanges(context, server);
			server.join(context);
			buildHouse(context, server);
			ExistingWorld.tour(context, server);
			fillInventoryAndChest(context, server);
			context.takeScreenshot("house");
			items = ExistingWorld.items(context);
			server.leave(context);
			server.stop(context);
		}

		// Whatever the game changes by itself would look like the mod's doing later. Water and lava go on flowing for a
		// while in new caves, so the player comes back, still without Ruby Gear, until a whole visit changes nothing.
		SavedWorld made = ExistingWorld.copyToRead(InstalledServer.worldFolder(), "made");
		List<String> changed;
		int visits = 0;

		do {
			StartupChecks.check(++visits <= MOST_VISITS, "The world does not come to rest");
			Map<Long, SavedWorld.Chunk> before = made.fullOverworldChunks();
			StartupChecks.check(before.size() >= 100, "Only " + before.size() + " chunks were explored");
			visitAgain(context, items);
			made = ExistingWorld.copyToRead(InstalledServer.worldFolder(), "visit-" + visits);
			changed = ExistingWorld.changedBlocks(before, made.fullOverworldChunks());
			LOGGER.info("Visit {} to {} chunks changed {}", visits, before.size(), ExistingWorld.some(changed));
		} while (!changed.isEmpty());

		StartupChecks.check(made.filesThatMentionRubyGear().isEmpty(), "The world mentions Ruby Gear");

		try {
			Files.writeString(gameDir.resolve(ITEMS_FILE), String.join("\n", items) + "\n");
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}

		TestRun.recordPassed(getClass());
	}

	private static void visitAgain(ClientGameTestContext context, List<String> items) {
		try (InstalledServer server = InstalledServer.startAgain(context, ExistingWorld.SERVER)) {
			server.join(context);
			List<String> now = ExistingWorld.items(context);
			StartupChecks.check(now.equals(items), "The items changed without Ruby Gear: " + items + ", " + now);
			ExistingWorld.tour(context, server);
			server.leave(context);
			server.stop(context);
		}
	}

	/** Plants, fire, weather, and animals change blocks at random. Without them, any difference later is a real one. */
	private static void stopRandomChanges(ClientGameTestContext context, InstalledServer server) {
		server.run(context, "gamerule random_tick_speed 0", "random_tick_speed");
		server.run(context, "gamerule fire_spread_radius_around_player 0", "fire_spread_radius_around_player");
		server.run(context, "gamerule advance_weather false", "advance_weather");
		server.run(context, "gamerule advance_time false", "advance_time");
		server.run(context, "gamerule spawn_mobs false", "spawn_mobs");
		server.run(context, "gamerule mob_griefing false", "mob_griefing");
		server.run(context, "time set day");
		server.run(context, "weather clear");
	}

	private static void buildHouse(ClientGameTestContext context, InstalledServer server) {
		server.run(context, "execute at " + ExistingWorld.PLAYER + " align xz positioned ~0.5 ~ ~0.5 positioned over "
				+ "motion_blocking_no_leaves run summon marker ~ ~1 ~ {Tags:[\"home\"]}", "Summoned");
		String home = ExistingWorld.AT_HOME;
		server.run(context, home + "fill ~-4 ~-3 ~-4 ~4 ~-1 ~4 cobblestone", "filled");
		server.run(context, home + "fill ~-4 ~ ~-4 ~4 ~4 ~4 oak_planks hollow", "filled");
		server.run(context, home + "fill ~-3 ~ ~-3 ~3 ~ ~3 red_carpet", "filled");
		server.run(context, home + "fill ~-1 ~1 ~-4 ~1 ~2 ~-4 glass", "filled");
		server.run(context, home + "setblock ~-4 ~ ~ oak_door[half=lower,facing=east]", "Changed");
		server.run(context, home + "setblock ~-4 ~1 ~ oak_door[half=upper,facing=east]", "Changed");
		server.run(context, home + "setblock ~3 ~1 ~3 lantern", "Changed");
		server.run(context, home + "setblock ~2 ~ ~ chest[facing=west]", "Changed");
		server.run(context, home + "setblock ~3 ~ ~-3 furnace[facing=south]", "Changed");
	}

	private static void fillInventoryAndChest(ClientGameTestContext context, InstalledServer server) {
		String player = "item replace entity " + ExistingWorld.PLAYER + " ";
		server.run(context, player + "hotbar.0 with diamond_pickaxe"
				+ "[enchantments={\"minecraft:efficiency\":4,\"minecraft:unbreaking\":3},damage=200]", "Replaced");
		server.run(context, player + "hotbar.1 with bread 12", "Replaced");
		server.run(context, player + "hotbar.8 with torch 41", "Replaced");
		server.run(context, player + "inventory.5 with oak_log 64", "Replaced");
		server.run(context, player + "armor.head with iron_helmet[damage=30]", "Replaced");
		server.run(context, player + "weapon.offhand with shield", "Replaced");
		String chest = ExistingWorld.AT_HOME + "item replace block ~2 ~ ~ ";
		server.run(context, chest + "container.0 with diamond 7", "Replaced");
		server.run(context, chest + "container.4 with iron_sword[custom_name=\"Old Friend\",damage=90]", "Replaced");
		server.run(context, chest + "container.13 with cobblestone 64", "Replaced");
		server.run(context, chest + "container.26 with emerald 3", "Replaced");
		context.waitTicks(20);
	}
}
