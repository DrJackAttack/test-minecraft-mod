package io.github.drjackattack.rubygear.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.github.drjackattack.rubygear.registry.RubyBlocks;

/**
 * Given a new world with Ruby Gear, when 1,024 Overworld chunks are generated, then they hold ruby ore, all of it below
 * height 16, about half as much as diamond ore, and each ruby ore in the version that matches the rock around it.
 */
// Cites TOR-02-sRS82pk, TOR-02-JWzTeum, TOR-02-AkRqHKL
public class RubyOreGenerationClientGameTest implements FabricClientGameTest {
	private static final Logger LOGGER = LoggerFactory.getLogger("rubygear-test");
	/** 32 by 32 chunks: at least the 1,000 the requirements name. */
	private static final int CHUNKS_ACROSS = 32;
	private static final String SEED = "rubygear";

	@Override
	public void runTest(ClientGameTestContext context) {
		if (TestRun.current() != TestRun.DEVELOPMENT) {
			return;
		}

		try (TestSingleplayerContext world = context.worldBuilder()
				.adjustSettings(RubyOreGenerationClientGameTest::defaultOverworld)
				.create()) {
			Counts counts = world.getServer().computeOnServer(server -> count(server.overworld()));
			LOGGER.info("Generated {} chunks: {}", CHUNKS_ACROSS * CHUNKS_ACROSS, counts);

			// TOR-02-sRS82pk
			StartupChecks.check(counts.ruby() > 0, "No ruby ore in " + counts.chunks() + " new chunks");
			StartupChecks.check(counts.rubyAt16OrAbove() == 0,
					counts.rubyAt16OrAbove() + " ruby ore blocks are at height 16 or above");

			// TOR-02-JWzTeum
			double ratio = counts.ruby() / (double) counts.diamond();
			StartupChecks.check(ratio >= 0.25 && ratio <= 0.75, String.format(
					"Ruby ore is %.0f%% of diamond ore (%d to %d), not 25%% to 75%%", ratio * 100, counts.ruby(),
					counts.diamond()));

			// TOR-02-AkRqHKL
			StartupChecks.check(counts.inStone() > 0, "No ruby ore was found in ordinary stone");
			StartupChecks.check(counts.inDeepslate() > 0, "No ruby ore was found in deepslate");
			StartupChecks.check(counts.wrongVersion() == 0,
					counts.wrongVersion() + " ruby ore blocks are in the version that does not match their rock");
		}
	}

	private static void defaultOverworld(WorldCreationUiState state) {
		state.setWorldType(new WorldCreationUiState.WorldTypeEntry(state.getSettings().worldgenLoadContext()
				.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.NORMAL)));
		state.setSeed(SEED);
	}

	/** Runs on the server thread. Asking for a chunk generates it in full. */
	private static Counts count(ServerLevel level) {
		Counts counts = new Counts();
		int half = CHUNKS_ACROSS / 2;

		for (int chunkX = -half; chunkX < half; chunkX++) {
			for (int chunkZ = -half; chunkZ < half; chunkZ++) {
				countChunk(level, level.getChunk(chunkX, chunkZ), counts);
			}
		}

		return counts;
	}

	private static void countChunk(ServerLevel level, LevelChunk chunk, Counts counts) {
		counts.chunks++;
		LevelChunkSection[] sections = chunk.getSections();

		for (int index = 0; index < sections.length; index++) {
			LevelChunkSection section = sections[index];

			if (!section.maybeHas(RubyOreGenerationClientGameTest::isCounted)) {
				continue;
			}

			int baseY = level.getSectionYFromSectionIndex(index) * 16;

			for (int y = 0; y < 16; y++) {
				for (int z = 0; z < 16; z++) {
					for (int x = 0; x < 16; x++) {
						BlockState state = section.getBlockState(x, y, z);

						if (isCounted(state)) {
							BlockPos pos = new BlockPos(chunk.getPos().getMinBlockX() + x, baseY + y,
									chunk.getPos().getMinBlockZ() + z);
							counts.add(level, pos, state);
						}
					}
				}
			}
		}
	}

	private static boolean isCounted(BlockState state) {
		return isRuby(state) || state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE);
	}

	private static boolean isRuby(BlockState state) {
		return state.is(RubyBlocks.RUBY_ORE) || state.is(RubyBlocks.DEEPSLATE_RUBY_ORE);
	}

	private static final class Counts {
		/** How many of an ore's six neighbours must be rock before the rock is trusted to say what it was placed in. */
		private static final int ROCK_NEEDED = 3;

		private int chunks;
		private int ruby;
		private int diamond;
		private int rubyAt16OrAbove;
		private int inStone;
		private int inDeepslate;
		private int wrongVersion;

		void add(ServerLevel level, BlockPos pos, BlockState state) {
			if (!isRuby(state)) {
				diamond++;
				return;
			}

			ruby++;

			if (pos.getY() >= 16) {
				rubyAt16OrAbove++;
			}

			// The rock around the ore says what it was placed in. Only ore with rock of one kind around it is judged,
			// and none from heights 0 to 7, where Minecraft mixes single blocks of deepslate into the stone.
			if (pos.getY() >= 0 && pos.getY() < 8) {
				return;
			}

			Block expected = rockAround(level, pos);

			if (expected == RubyBlocks.RUBY_ORE) {
				inStone++;
			} else if (expected == RubyBlocks.DEEPSLATE_RUBY_ORE) {
				inDeepslate++;
			}

			if (expected != null && !state.is(expected)) {
				wrongVersion++;
				StringBuilder around = new StringBuilder();

				for (Direction direction : Direction.values()) {
					around.append(direction).append('=')
							.append(level.getBlockState(pos.relative(direction)).getBlock()).append(' ');
				}

				LOGGER.warn("{} at {} has {}", state.getBlock(), pos, around);
			}
		}

		/**
		 * The ore that belongs here, or null when the rock around it does not say. An ore is judged only when every
		 * rock block next to it is plain stone, or every one is plain deepslate, with at least {@link #ROCK_NEEDED}
		 * of them. Granite, diorite, andesite, and tuff come in blobs; an ore may have been placed in a blob, or a
		 * blob written around the ore later from a neighbouring chunk, so an ore with one beside it is not judged.
		 * Other ore, air, and water or lava beside it are not rock and are skipped.
		 */
		private static Block rockAround(ServerLevel level, BlockPos pos) {
			int stone = 0;
			int deepslate = 0;

			for (Direction direction : Direction.values()) {
				BlockState neighbour = level.getBlockState(pos.relative(direction));

				if (neighbour.is(Blocks.STONE)) {
					stone++;
				} else if (neighbour.is(Blocks.DEEPSLATE)) {
					deepslate++;
				} else if (!isCounted(neighbour) && !neighbour.isAir() && neighbour.getFluidState().isEmpty()) {
					return null;
				}
			}

			if (stone >= ROCK_NEEDED && deepslate == 0) {
				return RubyBlocks.RUBY_ORE;
			}

			if (deepslate >= ROCK_NEEDED && stone == 0) {
				return RubyBlocks.DEEPSLATE_RUBY_ORE;
			}

			return null;
		}

		int chunks() {
			return chunks;
		}

		int ruby() {
			return ruby;
		}

		int diamond() {
			return diamond;
		}

		int rubyAt16OrAbove() {
			return rubyAt16OrAbove;
		}

		int inStone() {
			return inStone;
		}

		int inDeepslate() {
			return inDeepslate;
		}

		int wrongVersion() {
			return wrongVersion;
		}

		@Override
		public String toString() {
			return String.format(
					"ruby ore %d (in stone %d, in deepslate %d, wrong version %d, at y>=16 %d), diamond ore %d", ruby,
					inStone, inDeepslate, wrongVersion, rubyAt16OrAbove, diamond);
		}
	}
}
