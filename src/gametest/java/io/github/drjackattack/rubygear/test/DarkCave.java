package io.github.drjackattack.rubygear.test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * A helper with no tests in it: a closed stone room with no light at all, built by commands, and the light levels in
 * it. The light level of a spot is the one the F3 screen shows.
 */
final class DarkCave {
	/** Light maps hold every spot up to this many blocks from their centre, along each axis. */
	private static final int REACH = 15;
	private static final int SIZE = 2 * REACH + 1;

	private DarkCave() {
	}

	/** A stone box with one block of stone around the air from {@code from} to {@code to}. */
	static void build(Consumer<String> command, BlockPos from, BlockPos to) {
		command.accept("fill " + words(from.offset(-1, -1, -1)) + " " + words(to.offset(1, 1, 1)) + " stone hollow");
	}

	static void fill(Consumer<String> command, BlockPos from, BlockPos to, String block) {
		command.accept("fill " + words(from) + " " + words(to) + " " + block);
	}

	static void set(Consumer<String> command, BlockPos pos, String block) {
		command.accept("setblock " + words(pos) + " " + block);
	}

	static String words(BlockPos pos) {
		return pos.getX() + " " + pos.getY() + " " + pos.getZ();
	}

	private static int[] lightMap(Level level, BlockPos center) {
		int[] map = new int[SIZE * SIZE * SIZE];
		int index = 0;

		for (BlockPos pos : spots(center)) {
			map[index++] = level.getRawBrightness(pos, 0);
		}

		return map;
	}

	private static Iterable<BlockPos> spots(BlockPos center) {
		return BlockPos.betweenClosed(center.offset(-REACH, -REACH, -REACH), center.offset(REACH, REACH, REACH));
	}

	/** The light levels around center, as this player's game has them. */
	static int[] seen(ClientGameTestContext context, BlockPos center) {
		return context.computeOnClient(client -> lightMap(client.level, center));
	}

	/** The light levels around center, as the single-player world's server has them. */
	static int[] held(TestSingleplayerContext world, BlockPos center) {
		return world.getServer().computeOnServer(server -> lightMap(server.overworld(), center));
	}

	static int seenAt(ClientGameTestContext context, BlockPos pos) {
		return context.computeOnClient(client -> client.level.getRawBrightness(pos, 0));
	}

	static int heldAt(TestSingleplayerContext world, BlockPos pos) {
		return world.getServer().computeOnServer(server -> server.overworld().getRawBrightness(pos, 0));
	}

	/** Fails unless two light maps around center are the same, and says where they first differ. */
	static void checkSame(int[] expected, int[] actual, BlockPos center, String what) {
		List<String> found = new ArrayList<>();
		int index = 0;
		int differences = 0;

		for (BlockPos pos : spots(center)) {
			if (expected[index] != actual[index] && differences++ < 8) {
				found.add(words(pos) + ": " + expected[index] + " became " + actual[index]);
			}

			index++;
		}

		StartupChecks.check(differences == 0, what + ": " + differences + " spots differ, such as " + found);
	}
}
