package io.github.drjackattack.rubygear.test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * A survival player in the full ruby suit walks through a dark room with air, water, and plants, and ends the light in
 * each way there is. Each time, the room has the same blocks as before they came, and no light.
 */
// Cites TOR-06-0bM0GDG
public class SuitLightLeavesNothingClientGameTest implements FabricClientGameTest {
	private static final int FLOOR = -50;
	private static final BlockPos ROOM_FROM = new BlockPos(-10, FLOOR, -10);
	private static final BlockPos ROOM_TO = new BlockPos(10, FLOOR + 3, 10);
	/** Outside the room, on the ground of the flat world. */
	private static final String OUTSIDE = "0.5 -60 30.5";
	private static final String START = "-8.5 " + FLOOR + " 0.5 -90 0";
	/** Where the player stands when the blocks around are given many chances to change. */
	private static final BlockPos AMONG_PLANTS = new BlockPos(0, FLOOR, 2);
	private static final int ONE_SECOND = 20;

	/** Every block of the room and its floor, by name and state. */
	private record Room(List<String> blocks) {
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		if (TestRun.current() != TestRun.DEVELOPMENT) {
			return;
		}

		TestWorldSave save;
		Room before;

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();
			Consumer<String> command = world.getServer()::runCommand;
			command.accept("gamemode survival @a");
			command.accept("gamerule spawn_mobs false");
			command.accept("time set midnight");
			command.accept("tp @a " + OUTSIDE);
			command.accept("forceload add -16 -16 15 15");
			buildRoom(command);
			context.waitTicks(40);
			before = read(world);
			check(context, world, before, "Before the player arrived", true);

			nothingGrowsOrMelts(context, world, command, before);
			mushroomStays(context, world, command, before);
			takingAPieceOff(context, world, command, before);
			dying(context, world, command, before, false);
			dying(context, world, command, before, true);
			goingToTheNether(context, world, command, before);

			walkThrough(context, world, command);
			save = world.getWorldSave();
		}

		// Leaving the world: the room was saved while the suit gave light in it.
		try (TestSingleplayerContext world = save.open()) {
			world.getConnection().waitForChunksRender();
			context.waitTicks(ONE_SECOND);
			world.getServer().runCommand("tp @a " + OUTSIDE);
			context.waitFor(client -> client.player.getZ() > 25);
			context.waitTicks(ONE_SECOND);
			check(context, world, before, "After leaving the world", true);
		}
	}

	private static void buildRoom(Consumer<String> command) {
		DarkCave.build(command, ROOM_FROM.below(2), ROOM_TO);
		DarkCave.fill(command, ROOM_FROM.below(2), new BlockPos(10, FLOOR - 1, 10), "stone");
		DarkCave.fill(command, new BlockPos(-4, FLOOR - 1, -4), new BlockPos(2, FLOOR - 1, -2), "water");
		DarkCave.set(command, new BlockPos(-1, FLOOR - 1, -2), "seagrass");
		DarkCave.fill(command, new BlockPos(-6, FLOOR - 1, 3), new BlockPos(-3, FLOOR - 1, 5), "grass_block");
		DarkCave.fill(command, new BlockPos(-2, FLOOR - 1, 3), new BlockPos(-1, FLOOR - 1, 5), "dirt");
		DarkCave.set(command, new BlockPos(-4, FLOOR, 3), "oak_sapling");
		DarkCave.set(command, new BlockPos(-5, FLOOR, 4), "short_grass");
		DarkCave.fill(command, new BlockPos(1, FLOOR - 1, 2), new BlockPos(2, FLOOR - 1, 3), "ice");
		DarkCave.fill(command, new BlockPos(0, FLOOR, 4), new BlockPos(1, FLOOR, 4), "snow");
	}

	/** Random ticks, many at once, change nothing by the suit's light, though they do by a glowstone's. */
	private static void nothingGrowsOrMelts(ClientGameTestContext context, TestSingleplayerContext world,
			Consumer<String> command, Room before) {
		arrive(context, world, command, "0.5 " + FLOOR + " 2.5 -90 0");
		command.accept("gamerule random_tick_speed 500");
		context.waitTicks(200);
		check(context, world, before, "After many random ticks in the suit's light", false);

		command.accept("clear @a");
		command.accept("tp @a " + OUTSIDE);
		context.waitTicks(ONE_SECOND);
		DarkCave.set(command, AMONG_PLANTS, "glowstone");
		context.waitTicks(200);
		command.accept("gamerule random_tick_speed 0");
		DarkCave.set(command, AMONG_PLANTS, "air");
		StartupChecks.check(!read(world).equals(before), "Not even a glowstone's light changed a block");
		buildRoom(command);
		context.waitTicks(40);
		command.accept("kill @e[type=item]");
		check(context, world, before, "With the room built again", true);
		command.accept("gamerule random_tick_speed 3");
	}

	/** A mushroom, a plant of dark places, stays beside the lit player when a block changes next to it. */
	private static void mushroomStays(ClientGameTestContext context, TestSingleplayerContext world,
			Consumer<String> command, Room before) {
		BlockPos mushroom = new BlockPos(5, FLOOR, -5);
		BlockPos beside = mushroom.east();
		// No random ticks: mushrooms spread by themselves in the dark.
		command.accept("gamerule random_tick_speed 0");
		DarkCave.set(command, mushroom, "brown_mushroom");
		context.waitTicks(ONE_SECOND);
		arrive(context, world, command, "5.5 " + FLOOR + " -3.5 -90 0");
		placeAndRemove(context, command, beside);
		StartupChecks.check(blockAt(world, mushroom).contains("brown_mushroom"), "The suit's light uprooted it");

		command.accept("clear @a");
		command.accept("tp @a " + OUTSIDE);
		DarkCave.set(command, mushroom, "air");
		context.waitTicks(ONE_SECOND);
		check(context, world, before, "After the mushroom", true);
		command.accept("gamerule random_tick_speed 3");
	}

	private static void placeAndRemove(ClientGameTestContext context, Consumer<String> command, BlockPos pos) {
		DarkCave.set(command, pos, "stone");
		context.waitTicks(5);
		DarkCave.set(command, pos, "air");
		context.waitTicks(5);
	}

	private static void takingAPieceOff(ClientGameTestContext context, TestSingleplayerContext world,
			Consumer<String> command, Room before) {
		walkThrough(context, world, command);
		command.accept("item replace entity @a armor.chest with air");
		context.waitTicks(ONE_SECOND);
		check(context, world, before, "After taking a piece off", true);
		command.accept("clear @a");
		command.accept("tp @a " + OUTSIDE);
	}

	private static void dying(ClientGameTestContext context, TestSingleplayerContext world, Consumer<String> command,
			Room before, boolean keepInventory) {
		command.accept("gamerule keep_inventory " + keepInventory);
		walkThrough(context, world, command);
		command.accept("kill @a");
		context.waitForScreen(DeathScreen.class);
		context.waitTicks(ONE_SECOND);
		check(context, world, before, "After dying, with keep_inventory " + keepInventory, true);
		context.waitTicks(ONE_SECOND);
		context.clickScreenButton("deathScreen.respawn");
		context.waitFor(client -> client.gui.screen() == null && client.player.isAlive());
		context.waitTicks(ONE_SECOND);
		check(context, world, before, "After respawning, with keep_inventory " + keepInventory, true);
		command.accept("kill @e[type=item]");
		command.accept("clear @a");
		command.accept("gamerule keep_inventory false");
		command.accept("tp @a " + OUTSIDE);
	}

	private static void goingToTheNether(ClientGameTestContext context, TestSingleplayerContext world,
			Consumer<String> command, Room before) {
		walkThrough(context, world, command);
		// Whatever is where they arrive in the Nether must not hurt them.
		command.accept("effect give @a resistance infinite 4");
		command.accept("effect give @a fire_resistance infinite");
		command.accept("execute in minecraft:the_nether run tp @a 0.5 80 0.5");
		context.waitFor(client -> client.level != null && client.level.dimension() == Level.NETHER
				&& client.gui.screen() == null, 1200);
		context.waitTicks(ONE_SECOND);
		StartupChecks.check(read(world).equals(before), "Blocks changed after going to the Nether");
		StartupChecks.check(heldLight(world) == 0, "Light was left after going to the Nether");

		command.accept("clear @a");
		command.accept("execute in minecraft:overworld run tp @a " + OUTSIDE);
		context.waitFor(client -> client.level != null && client.level.dimension() == Level.OVERWORLD
				&& client.gui.screen() == null, 1200);
		world.getConnection().waitForChunksRender();
		context.waitTicks(ONE_SECOND);
		check(context, world, before, "Back from the Nether", true);
	}

	/** Puts the player in the room in the full suit and waits until it gives light there. */
	private static void arrive(ClientGameTestContext context, TestSingleplayerContext world, Consumer<String> command,
			String place) {
		command.accept("tp @a " + place);
		context.waitFor(client -> client.player.getY() > FLOOR - 1 && client.player.onGround());
		command.accept("item replace entity @a armor.head with rubygear:ruby_helmet");
		command.accept("item replace entity @a armor.chest with rubygear:ruby_chestplate");
		command.accept("item replace entity @a armor.legs with rubygear:ruby_leggings");
		command.accept("item replace entity @a armor.feet with rubygear:ruby_boots");
		context.waitTicks(ONE_SECOND);
		BlockPos at = context.computeOnClient(client -> client.player.blockPosition());
		StartupChecks.check(DarkCave.seenAt(context, at) == 15 && DarkCave.heldAt(world, at) == 15,
				"The suit gives no light in the room");
	}

	private static void walkThrough(ClientGameTestContext context, TestSingleplayerContext world,
			Consumer<String> command) {
		arrive(context, world, command, START);
		context.getInput().holdKey(options -> options.keyUp);
		context.waitFor(client -> client.player.getX() > 6, 600);
		context.getInput().releaseKey(options -> options.keyUp);
		context.waitTicks(5);
	}

	private static String blockAt(TestSingleplayerContext world, BlockPos pos) {
		return world.getServer().computeOnServer(server -> server.overworld().getBlockState(pos).toString());
	}

	private static Room read(TestSingleplayerContext world) {
		return world.getServer().computeOnServer(server -> {
			List<String> blocks = new ArrayList<>();

			for (BlockPos pos : BlockPos.betweenClosed(ROOM_FROM.below(), ROOM_TO)) {
				blocks.add(server.overworld().getBlockState(pos).toString());
			}

			return new Room(blocks);
		});
	}

	/** The brightest light level anywhere in the room, on the server. */
	private static int heldLight(TestSingleplayerContext world) {
		return world.getServer().computeOnServer(server -> brightest(server.overworld()));
	}

	private static int brightest(Level level) {
		int brightest = 0;

		for (BlockPos pos : BlockPos.betweenClosed(ROOM_FROM.below(), ROOM_TO)) {
			brightest = Math.max(brightest, level.getRawBrightness(pos, 0));
		}

		return brightest;
	}

	/** The room has the blocks it had before and, where asked, no light on the server or in the player's game. */
	private static void check(ClientGameTestContext context, TestSingleplayerContext world, Room before, String when,
			boolean dark) {
		Room now = read(world);

		if (!now.equals(before)) {
			List<String> changes = new ArrayList<>();

			for (int i = 0; i < before.blocks().size() && changes.size() < 8; i++) {
				if (!before.blocks().get(i).equals(now.blocks().get(i))) {
					changes.add(before.blocks().get(i) + " became " + now.blocks().get(i));
				}
			}

			throw new AssertionError(when + ": blocks changed, such as " + changes);
		}

		if (dark) {
			int held = heldLight(world);
			int seen = context.computeOnClient(client -> brightest(client.level));
			StartupChecks.check(held == 0 && seen == 0,
					when + ": light was left, " + held + " on the server and " + seen + " in the game");
		}
	}
}
