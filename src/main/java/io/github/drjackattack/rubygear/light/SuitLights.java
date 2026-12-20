package io.github.drjackattack.rubygear.light;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * The light of all the full ruby suits in one world, on a server or in a player's game. Only the thread that runs the
 * world changes it; any thread may read it.
 */
public final class SuitLights {
	/** How often a light that met a chunk that was not loaded is spread again. */
	private static final int RETRY_TICKS = 10;
	/** More than 0 while the current thread must not see any suit's light. */
	private static final ThreadLocal<int[]> HIDDEN = ThreadLocal.withInitial(() -> new int[1]);
	private static final SuitLight[] NONE = new SuitLight[0];

	private volatile SuitLight[] lights = NONE;
	/** Set when a block changed where a light reaches. */
	private volatile boolean stale;
	private int ticks;

	/** The lights before and after an update. */
	public static final class Change {
		private final SuitLight[] before;
		private final SuitLight[] after;

		private Change(SuitLight[] before, SuitLight[] after) {
			this.before = before;
			this.after = after;
		}

		/** Calls action with every spot whose suit light differs. A spot may be passed more than once. */
		public void forEachChangedSpot(Consumer<BlockPos> action) {
			visit(before, after, action);
			visit(after, before, action);
		}

		/** Looks at the spots around each light that is in one list and not in the other. */
		private void visit(SuitLight[] these, SuitLight[] others, Consumer<BlockPos> action) {
			BlockPos.MutableBlockPos spot = new BlockPos.MutableBlockPos();

			for (SuitLight light : these) {
				if (Arrays.asList(others).contains(light)) {
					continue;
				}

				for (int x = -SuitLight.REACH; x <= SuitLight.REACH; x++) {
					for (int y = -SuitLight.REACH; y <= SuitLight.REACH; y++) {
						for (int z = -SuitLight.REACH; z <= SuitLight.REACH; z++) {
							spot.setWithOffset(light.source(), x, y, z);

							if (highest(before, spot) != highest(after, spot)) {
								action.accept(spot);
							}
						}
					}
				}
			}
		}
	}

	/** Runs action as if no one wore a suit, as far as this thread can tell. */
	public static <T> T withoutSuits(Supplier<T> action) {
		int[] depth = HIDDEN.get();
		depth[0]++;

		try {
			return action.get();
		} finally {
			depth[0]--;
		}
	}

	/** The light the suits give the spot: that of the one that gives it most. */
	public int levelAt(BlockPos pos) {
		SuitLight[] now = lights;

		if (now.length == 0 || HIDDEN.get()[0] > 0) {
			return 0;
		}

		return highest(now, pos);
	}

	private static int highest(SuitLight[] lights, BlockPos pos) {
		int highest = 0;

		for (SuitLight light : lights) {
			highest = Math.max(highest, light.levelAt(pos));
		}

		return highest;
	}

	/** A block changed in a way that matters to light. */
	public void blockChanged(BlockPos pos) {
		for (SuitLight light : lights) {
			if (light.reaches(pos)) {
				stale = true;
				return;
			}
		}
	}

	/**
	 * Makes these the lights of the world: one at each of the sources. Returns what changed, or null if nothing did.
	 */
	Change update(Level level, List<BlockPos> sources) {
		SuitLight[] before = lights;

		if (before.length == 0 && sources.isEmpty()) {
			return null;
		}

		boolean retry = ++ticks % RETRY_TICKS == 0;
		// Cleared before spreading, so that a change that comes meanwhile is not lost.
		boolean changedBlocks = stale;

		if (changedBlocks) {
			stale = false;
		}

		List<SuitLight> next = new ArrayList<>(sources.size());
		boolean changed = false;

		// Wearers in the same block share one light.
		for (BlockPos source : new LinkedHashSet<>(sources)) {
			SuitLight old = at(before, source);

			if (old == null || changedBlocks || retry && !old.complete()) {
				next.add(SuitLight.spread(level, source));
				changed = true;
			} else {
				next.add(old);
			}
		}

		if (!changed && next.size() == before.length) {
			return null;
		}

		SuitLight[] after = next.toArray(NONE);
		lights = after;
		return new Change(before, after);
	}

	private static SuitLight at(SuitLight[] lights, BlockPos source) {
		for (SuitLight light : lights) {
			if (light.source().equals(source)) {
				return light;
			}
		}

		return null;
	}
}
