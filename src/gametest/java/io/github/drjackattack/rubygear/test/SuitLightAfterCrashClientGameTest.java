package io.github.drjackattack.rubygear.test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;

/**
 * An installed server saves its world while a player in the full ruby suit lights a dark room, and is then killed. When
 * it runs again, without that player, the room has the blocks it had before they came, and no light.
 */
// Cites TOR-06-7T1Pznc
public class SuitLightAfterCrashClientGameTest implements FabricClientGameTest {
	/** A flat world's grass is at height -61. */
	private static final int FLOOR = -60;
	private static final BlockPos ROOM_FROM = new BlockPos(-6, FLOOR, -6);
	private static final BlockPos ROOM_TO = new BlockPos(6, FLOOR + 3, 6);
	private static final BlockPos PLAYER = new BlockPos(0, FLOOR, 0);
	private static final List<BlockPos> SPOTS = List.of(PLAYER, PLAYER.above(), new BlockPos(5, FLOOR, 5),
			new BlockPos(-5, FLOOR + 3, -5), new BlockPos(3, FLOOR, -2), new BlockPos(-3, FLOOR, 3));

	@Override
	public void runTest(ClientGameTestContext context) {
		if (TestRun.current() != TestRun.INSTALLED) {
			return;
		}

		new InstalledMods(FabricLoader.getInstance().getGameDir()).holdOnlyFabricApiAndRubyGear();
		Path saves = FabricLoader.getInstance().getGameDir().resolve("suit-light-crash");
		TestFiles.delete(saves);
		Map<Long, SavedWorld.Chunk> before;

		try (InstalledServer server = InstalledServer.start(context)) {
			server.mods().holdOnlyFabricApiAndRubyGear();
			Consumer<String> command = text -> server.run(context, text);
			command.accept("gamerule spawn_mobs false");
			command.accept("gamerule advance_time false");
			// So that only the mod could change a block.
			command.accept("gamerule random_tick_speed 0");
			command.accept("forceload add -16 -16 15 15");
			buildRoom(command);
			context.waitTicks(40);
			before = save(context, server, saves.resolve("before"));

			server.join(context);
			command.accept("tp @a 0.5 " + FLOOR + " 0.5");
			context.waitFor(client -> client.player.blockPosition().equals(PLAYER));
			command.accept("item replace entity @a armor.head with rubygear:ruby_helmet");
			command.accept("item replace entity @a armor.chest with rubygear:ruby_chestplate");
			command.accept("item replace entity @a armor.legs with rubygear:ruby_leggings");
			command.accept("item replace entity @a armor.feet with rubygear:ruby_boots");
			context.waitTicks(20);
			int lit = DarkCave.seenAt(context, PLAYER);
			StartupChecks.check(lit == 15, "The light level where the player stands is " + lit);
			// The console's check for darkness has to be able to fail.
			server.run(context, darkAt(PLAYER), "Test failed");
			server.run(context, "save-all flush", "Saved the game");

			server.kill(context);
			context.waitTicks(20);

			if (context.computeOnClient(client -> client.level != null)) {
				InstalledServer.disconnect(context);
			}

			context.setScreen(TitleScreen::new);
		}

		try (InstalledServer server = InstalledServer.startAgain(context, Map.of("generate-structures", "false"))) {
			context.waitTicks(40);

			for (BlockPos spot : SPOTS) {
				server.run(context, darkAt(spot), "Test passed");
			}

			server.stop(context);
		}

		checkSameBlocks(before, chunksOf(InstalledServer.worldFolder(), saves.resolve("after")));
		TestRun.recordPassed(getClass());
	}

	/** A closed room with air, water, and plants. */
	private static void buildRoom(Consumer<String> command) {
		DarkCave.build(command, ROOM_FROM, ROOM_TO);
		DarkCave.fill(command, new BlockPos(2, FLOOR - 1, -5), new BlockPos(5, FLOOR - 1, -3), "water");
		DarkCave.set(command, new BlockPos(3, FLOOR - 2, -4), "dirt");
		DarkCave.set(command, new BlockPos(3, FLOOR - 1, -4), "seagrass");
		DarkCave.fill(command, new BlockPos(-5, FLOOR - 1, 2), new BlockPos(-2, FLOOR - 1, 5), "grass_block");
		DarkCave.set(command, new BlockPos(-4, FLOOR, 3), "short_grass");
		DarkCave.set(command, new BlockPos(-3, FLOOR, 4), "oak_sapling");
	}

	/** A console command that answers "Test passed" only where the light level is 0. */
	private static String darkAt(BlockPos pos) {
		return "execute positioned " + DarkCave.words(pos) + " if predicate "
				+ "{type:\"minecraft:location_check\",predicate:{light:{light:0}}}";
	}

	/** Has the server write its world to disk, and reads the blocks from a copy. */
	private static Map<Long, SavedWorld.Chunk> save(ClientGameTestContext context, InstalledServer server, Path copy) {
		server.run(context, "save-all flush", "Saved the game");
		return chunksOf(InstalledServer.worldFolder(), copy);
	}

	private static Map<Long, SavedWorld.Chunk> chunksOf(Path world, Path copy) {
		String region = "dimensions/minecraft/overworld/region";
		TestFiles.copy(world.resolve(region), copy.resolve(region));
		return new SavedWorld(copy).fullOverworldChunks();
	}

	/** Compares every block of the chunks that hold the room. */
	private static void checkSameBlocks(Map<Long, SavedWorld.Chunk> before, Map<Long, SavedWorld.Chunk> after) {
		List<String> differences = new ArrayList<>();

		for (int x = -1; x <= 0; x++) {
			for (int z = -1; z <= 0; z++) {
				long chunk = new ChunkPos(x, z).pack();
				StartupChecks.check(before.containsKey(chunk) && after.containsKey(chunk),
						"A chunk of the room was not saved: " + x + " " + z);
				differences.addAll(before.get(chunk).differences(after.get(chunk)));
			}
		}

		StartupChecks.check(differences.isEmpty(), "Blocks changed: "
				+ differences.subList(0, Math.min(8, differences.size())));
	}
}
