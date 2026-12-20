package io.github.drjackattack.rubygear.test;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javax.imageio.ImageIO;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import io.github.drjackattack.rubygear.registry.RubyItems;

/**
 * A survival player wears ruby armor in caves with no light, and the light level is read where the F3 screen reads it,
 * in the player's game and on the world's server.
 */
public class RubySuitLightClientGameTest implements FabricClientGameTest {
	/** Within this many ticks, 1 second, the light has to be as the requirement says. */
	private static final int ONE_SECOND = 20;
	/** The height the player's feet are at in the caves. */
	private static final int FLOOR = -50;

	/** The cave with a pool in its floor. */
	private static final BlockPos CAVE_FROM = new BlockPos(-14, FLOOR, -14);
	private static final BlockPos CAVE_TO = new BlockPos(14, FLOOR + 5, 14);
	private static final BlockPos SLAB = new BlockPos(2, FLOOR, 3);
	private static final BlockPos TUNNEL_FROM = new BlockPos(-31, FLOOR, 25);
	private static final BlockPos TUNNEL_TO = new BlockPos(34, FLOOR + 2, 27);

	@Override
	public void runTest(ClientGameTestContext context) {
		if (TestRun.current() != TestRun.DEVELOPMENT) {
			return;
		}

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();
			Consumer<String> command = world.getServer()::runCommand;
			command.accept("gamemode survival @a");
			command.accept("gamerule spawn_mobs false");
			command.accept("time set midnight");
			buildCave(command);

			keepsShiningUnderwater(context, world, command);
			fourthPieceLightsLikeGlowstone(context, world, command);
			threePiecesGiveNoLight(context, world, command);
			lightMovesWithThePlayer(context, world, command);
			takingAPieceOffEndsTheLight(context, world, command);
		}
	}

	/**
	 * A room with a floor thick enough to hold a pool four blocks deep, with blocks that stop or dim light in their own
	 * ways, and beside it a tunnel.
	 */
	private static void buildCave(Consumer<String> command) {
		DarkCave.build(command, CAVE_FROM.below(5), CAVE_TO);
		DarkCave.fill(command, CAVE_FROM.below(5), new BlockPos(14, FLOOR - 1, 14), "stone");
		DarkCave.fill(command, new BlockPos(4, FLOOR - 4, -3), new BlockPos(8, FLOOR - 1, 3), "water");
		DarkCave.fill(command, new BlockPos(-3, FLOOR, 2), new BlockPos(-3, FLOOR + 5, 2), "stone");
		DarkCave.fill(command, new BlockPos(-3, FLOOR, -5), new BlockPos(-2, FLOOR + 5, -5), "stone");
		DarkCave.fill(command, new BlockPos(0, FLOOR, -4), new BlockPos(3, FLOOR + 2, -4), "glass");
		DarkCave.set(command, SLAB, "stone_slab");
		DarkCave.set(command, new BlockPos(-2, FLOOR, -2), "oak_stairs");
		DarkCave.fill(command, new BlockPos(-5, FLOOR, -1), new BlockPos(-5, FLOOR + 1, 1),
				"oak_leaves[persistent=true]");
		DarkCave.build(command, TUNNEL_FROM, TUNNEL_TO);
	}

	// Cites TOR-06-ilDRbKl
	private static void fourthPieceLightsLikeGlowstone(ClientGameTestContext context, TestSingleplayerContext world,
			Consumer<String> command) {
		for (String place : new String[] {"0.5 " + FLOOR + " 0.5 -90 20", "2.5 " + (FLOOR + 0.5) + " 3.5 -90 20"}) {
			standAt(context, command, place);
			List<Item> suit = suit();
			giveHotbar(command, suit);
			suit.subList(0, 3).forEach(piece -> WornLooks.putOn(context, piece));
			context.waitTicks(ONE_SECOND);
			BlockPos at = context.computeOnClient(client -> client.player.blockPosition());
			checkLight(context, world, at, 0, "With three pieces on");
			double dark = brightness(context, "suit-dark");

			WornLooks.putOn(context, suit.get(3));
			context.waitTicks(ONE_SECOND);
			checkLight(context, world, at, 15, "With the fourth piece on");
			double lit = brightness(context, "suit-lit");
			StartupChecks.check(lit > dark * 1.5 + 5,
					"The picture is hardly brighter with the suit on: " + dark + " became " + lit);
			compareWithGlowstone(context, world, command, at);
		}
	}

	/** The light the suit gave around the player, against that of a glowstone where the player stood. */
	private static void compareWithGlowstone(ClientGameTestContext context, TestSingleplayerContext world,
			Consumer<String> command, BlockPos at) {
		int[] seen = DarkCave.seen(context, at);
		int[] held = DarkCave.held(world, at);
		command.accept("clear @a");
		standAt(context, command, "12.5 " + FLOOR + " 12.5 -90 0");
		DarkCave.set(command, at, "glowstone");
		context.waitTicks(ONE_SECOND);
		DarkCave.checkSame(DarkCave.seen(context, at), seen, at, "In the game, glowstone and suit differ");
		DarkCave.checkSame(DarkCave.held(world, at), held, at, "On the server, glowstone and suit differ");
		DarkCave.set(command, at, at.equals(SLAB) ? "stone_slab" : "air");
		context.waitTicks(ONE_SECOND);
	}

	// Cites TOR-06-jZgZajQ
	private static void threePiecesGiveNoLight(ClientGameTestContext context, TestSingleplayerContext world,
			Consumer<String> command) {
		List<Item> netherite = List.of(Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS,
				Items.NETHERITE_BOOTS);
		standAt(context, command, "0.5 " + FLOOR + " 0.5 -90 0");
		BlockPos at = new BlockPos(0, FLOOR, 0);

		for (int missing = 0; missing < 4; missing++) {
			for (boolean filled : new boolean[] {false, true}) {
				List<Item> worn = new ArrayList<>(suit());

				if (filled) {
					worn.set(missing, netherite.get(missing));
				} else {
					worn.remove(missing);
				}

				command.accept("clear @a");
				giveHotbar(command, worn);
				worn.forEach(piece -> WornLooks.putOn(context, piece));

				for (int tick = 0; tick < ONE_SECOND; tick++) {
					checkLight(context, world, at, 0, "Wearing " + worn);
					context.waitTick();
				}
			}
		}

		command.accept("clear @a");
	}

	// Cites TOR-06-PSKCpRm
	private static void lightMovesWithThePlayer(ClientGameTestContext context, TestSingleplayerContext world,
			Consumer<String> command) {
		standAt(context, command, "-28.5 " + FLOOR + " 26.5 -90 0");
		BlockPos start = new BlockPos(-29, FLOOR, 26);
		wearSuit(command);
		context.waitTicks(ONE_SECOND);
		checkLight(context, world, start, 15, "At the start of the tunnel");

		context.getInput().holdKey(options -> options.keyUp);
		context.waitFor(client -> client.player.getX() >= 11.5, 600);
		context.getInput().releaseKey(options -> options.keyUp);
		context.waitTicks(ONE_SECOND);

		BlockPos end = context.computeOnClient(client -> client.player.blockPosition());
		StartupChecks.check(end.getX() - start.getX() >= 40, "The player walked only to " + DarkCave.words(end));
		checkLight(context, world, end, 15, "Where the player stopped");
		checkLight(context, world, start, 0, "Where the player started");
		command.accept("clear @a");
	}

	// Cites TOR-06-6eyylCD
	private static void takingAPieceOffEndsTheLight(ClientGameTestContext context, TestSingleplayerContext world,
			Consumer<String> command) {
		standAt(context, command, "0.5 " + FLOOR + " 0.5 -90 0");
		BlockPos at = new BlockPos(0, FLOOR, 0);
		wearSuit(command);
		context.waitTicks(ONE_SECOND);
		checkLight(context, world, at, 15, "With the suit on");

		// The inventory screen's slots 5 to 8 hold the armor, and slot 9 is the first one below them.
		for (int slot = 5; slot <= 8; slot++) {
			moveInInventory(context, slot, 9);
			context.waitTicks(ONE_SECOND);
			checkLight(context, world, at, 0, "With the piece of slot " + slot + " off");

			moveInInventory(context, 9, slot);
			context.waitTicks(ONE_SECOND);
			checkLight(context, world, at, 15, "With the piece of slot " + slot + " back on");
		}

		command.accept("clear @a");
	}

	private static void moveInInventory(ClientGameTestContext context, int from, int to) {
		context.getInput().pressKey(options -> options.keyInventory);
		context.waitForScreen(InventoryScreen.class);
		Hands.moveStack(context, from, to);
		Hands.closeScreen(context);
	}

	/** The four pieces, head first. A method, not a constant: the game loads this class in runs without Ruby Gear. */
	private static List<Item> suit() {
		return List.of(RubyItems.RUBY_HELMET, RubyItems.RUBY_CHESTPLATE, RubyItems.RUBY_LEGGINGS,
				RubyItems.RUBY_BOOTS);
	}

	private static void giveHotbar(Consumer<String> command, List<Item> items) {
		for (int slot = 0; slot < items.size(); slot++) {
			command.accept("item replace entity @a hotbar." + slot + " with "
					+ BuiltInRegistries.ITEM.getKey(items.get(slot)));
		}
	}

	/** How bright the picture of the world is on average, from 0 to 255, without the hand and the HUD. */
	private static double brightness(ClientGameTestContext context, String name) {
		context.getInput().pressKey(options -> options.keyToggleGui);
		context.waitTicks(ONE_SECOND);
		Path screenshot = context.takeScreenshot(name);
		context.getInput().pressKey(options -> options.keyToggleGui);
		context.waitTick();

		try {
			BufferedImage image = ImageIO.read(screenshot.toFile());
			long sum = 0;

			for (int x = 0; x < image.getWidth(); x++) {
				for (int y = 0; y < image.getHeight(); y++) {
					int rgb = image.getRGB(x, y);
					sum += ((rgb >> 16) & 0xFF) + ((rgb >> 8) & 0xFF) + (rgb & 0xFF);
				}
			}

			return sum / (3.0 * image.getWidth() * image.getHeight());
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	// Cites TOR-06-ROFrTkD
	private static void keepsShiningUnderwater(ClientGameTestContext context, TestSingleplayerContext world,
			Consumer<String> command) {
		standAt(context, command, "2.5 " + FLOOR + " 0.5 -90 0");
		wearSuit(command);
		context.waitTicks(ONE_SECOND);
		checkLight(context, world, new BlockPos(2, FLOOR, 0), 15, "Beside the water");

		context.getInput().holdKey(options -> options.keyUp);
		context.waitFor(client -> client.player.getX() > 5.5);
		context.getInput().releaseKey(options -> options.keyUp);
		context.waitFor(client -> client.player.isUnderWater() && client.player.onGround());
		context.waitTicks(ONE_SECOND);

		BlockPos at = context.computeOnClient(client -> client.player.blockPosition());
		checkLight(context, world, at, 15, "Underwater");
		context.takeScreenshot("suit-underwater");
		command.accept("clear @a");
	}

	/** Puts the player there and waits until their game has them there. */
	private static void standAt(ClientGameTestContext context, Consumer<String> command, String place) {
		command.accept("tp @a " + place);
		String[] words = place.split(" ");
		double x = Double.parseDouble(words[0]);
		double z = Double.parseDouble(words[2]);
		context.waitFor(client -> Math.abs(client.player.getX() - x) < 0.6 && Math.abs(client.player.getZ() - z) < 0.6
				&& client.player.onGround());
	}

	private static void wearSuit(Consumer<String> command) {
		command.accept("item replace entity @a armor.head with rubygear:ruby_helmet");
		command.accept("item replace entity @a armor.chest with rubygear:ruby_chestplate");
		command.accept("item replace entity @a armor.legs with rubygear:ruby_leggings");
		command.accept("item replace entity @a armor.feet with rubygear:ruby_boots");
	}

	/** Checks the light level of a spot in the player's game and on the server. */
	private static void checkLight(ClientGameTestContext context, TestSingleplayerContext world, BlockPos pos,
			int level, String when) {
		int seen = DarkCave.seenAt(context, pos);
		int held = DarkCave.heldAt(world, pos);
		StartupChecks.check(seen == level && held == level, when + ": the light level at " + DarkCave.words(pos)
				+ " should be " + level + ", but the game has " + seen + " and the server " + held);
	}
}
