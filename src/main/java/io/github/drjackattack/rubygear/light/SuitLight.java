package io.github.drjackattack.rubygear.light;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.lighting.LightEngine;
import net.minecraft.world.phys.shapes.Shapes;

/**
 * One full ruby suit's light: the block it shines from and the level it gives each spot around that block. It spreads
 * by the rules Minecraft spreads a glowstone's light, but it is only kept here, never written into the world.
 */
public final class SuitLight {
	/** The level at the wearer, as glowstone's. */
	private static final int BRIGHTEST = 15;
	/** Light loses at least one level for each block, so it cannot reach farther than this. */
	static final int REACH = BRIGHTEST - 1;
	private static final int SIZE = 2 * REACH + 1;
	private static final Direction[] DIRECTIONS = Direction.values();

	private final BlockPos source;
	private final byte[] levels;
	private final boolean complete;

	private SuitLight(BlockPos source, byte[] levels, boolean complete) {
		this.source = source;
		this.levels = levels;
		this.complete = complete;
	}

	/**
	 * The light of a suit at source, through the blocks that are there now. It never loads a chunk: a chunk that is not
	 * loaded stops the light, and the light is then not {@link #complete}.
	 */
	static SuitLight spread(Level level, BlockPos source) {
		byte[] levels = new byte[SIZE * SIZE * SIZE];
		boolean complete = true;
		ChunkAccess[][] chunks = new ChunkAccess[4][4];
		int firstChunkX = SectionPos.blockToSectionCoord(source.getX() - REACH);
		int firstChunkZ = SectionPos.blockToSectionCoord(source.getZ() - REACH);

		// One list of spots for each level, worked from the brightest down.
		List<List<BlockPos>> spots = new ArrayList<>();

		for (int light = 0; light <= BRIGHTEST; light++) {
			spots.add(new ArrayList<>());
		}

		levels[index(0, 0, 0)] = BRIGHTEST;
		spots.get(BRIGHTEST).add(source.immutable());

		for (int light = BRIGHTEST; light > 1; light--) {
			for (BlockPos from : spots.get(light)) {
				// A brighter way may have reached this spot after it was listed.
				if (levelIn(levels, source, from) != light) {
					continue;
				}

				// The wearer's own block has no shape, as a glowstone has none that holds its light in.
				BlockState fromState = from.equals(source) ? Blocks.AIR.defaultBlockState()
						: chunks[SectionPos.blockToSectionCoord(from.getX()) - firstChunkX]
								[SectionPos.blockToSectionCoord(from.getZ()) - firstChunkZ].getBlockState(from);

				for (Direction direction : DIRECTIONS) {
					BlockPos to = from.relative(direction);
					int current = levelIn(levels, source, to);

					if (current < 0 || current >= light - 1) {
						continue;
					}

					int chunkX = SectionPos.blockToSectionCoord(to.getX()) - firstChunkX;
					int chunkZ = SectionPos.blockToSectionCoord(to.getZ()) - firstChunkZ;
					ChunkAccess chunk = chunks[chunkX][chunkZ];

					if (chunk == null) {
						chunk = level.getChunkSource().getChunkNow(firstChunkX + chunkX, firstChunkZ + chunkZ);

						if (chunk == null) {
							complete = false;
							continue;
						}

						chunks[chunkX][chunkZ] = chunk;
					}

					BlockState toState = chunk.getBlockState(to);
					int next = light - Math.max(1, toState.getLightDampening());

					if (next <= current || Shapes.faceShapeOccludes(LightEngine.getOcclusionShape(fromState, direction),
							LightEngine.getOcclusionShape(toState, direction.getOpposite()))) {
						continue;
					}

					levels[index(to.getX() - source.getX(), to.getY() - source.getY(),
							to.getZ() - source.getZ())] = (byte) next;
					spots.get(next).add(to);
				}
			}
		}

		return new SuitLight(source.immutable(), levels, complete);
	}

	private static int index(int x, int y, int z) {
		return ((y + REACH) * SIZE + z + REACH) * SIZE + x + REACH;
	}

	/** The level at pos, or -1 outside the box the light can reach. */
	private static int levelIn(byte[] levels, BlockPos source, BlockPos pos) {
		int x = pos.getX() - source.getX();
		int y = pos.getY() - source.getY();
		int z = pos.getZ() - source.getZ();

		if (Math.abs(x) > REACH || Math.abs(y) > REACH || Math.abs(z) > REACH) {
			return -1;
		}

		return levels[index(x, y, z)];
	}

	BlockPos source() {
		return source;
	}

	/** Whether every chunk the light reached for was there. */
	boolean complete() {
		return complete;
	}

	int levelAt(BlockPos pos) {
		return Math.max(0, levelIn(levels, source, pos));
	}

	/** Whether a change of the block at pos could change this light. */
	boolean reaches(BlockPos pos) {
		return levelIn(levels, source, pos) >= 0;
	}
}
