package io.github.drjackattack.rubygear.client;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.SectionPos;

import io.github.drjackattack.rubygear.light.SuitLightTracker;
import io.github.drjackattack.rubygear.light.SuitLights;

/** Shows the ruby suits' light in the player's game, on this player and on others. */
final class SuitLightView {
	private SuitLightView() {
	}

	static void register() {
		ClientTickEvents.END_LEVEL_TICK.register(level -> {
			SuitLights.Change change = SuitLightTracker.update(level);

			if (change != null) {
				redraw(level, change);
			}
		});
	}

	/** Has the game draw again each part of the world where the light changed. */
	private static void redraw(ClientLevel level, SuitLights.Change change) {
		LongSet sections = new LongOpenHashSet();
		change.forEachChangedSpot(spot -> {
			// Smooth lighting reads the neighbouring blocks, which may belong to the next section.
			for (int x = section(spot.getX() - 1); x <= section(spot.getX() + 1); x++) {
				for (int y = section(spot.getY() - 1); y <= section(spot.getY() + 1); y++) {
					for (int z = section(spot.getZ() - 1); z <= section(spot.getZ() + 1); z++) {
						sections.add(SectionPos.asLong(x, y, z));
					}
				}
			}
		});

		for (long section : sections) {
			int x = SectionPos.x(section);
			int y = SectionPos.y(section);
			int z = SectionPos.z(section);
			level.setSectionRangeDirty(x, y, z, x, y, z);
		}
	}

	private static int section(int block) {
		return SectionPos.blockToSectionCoord(block);
	}
}
