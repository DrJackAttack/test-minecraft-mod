package io.github.drjackattack.rubygear.light;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;

import io.github.drjackattack.rubygear.registry.RubyItems;

/**
 * Who wears the full ruby suit, and where. The server and each player's game work this out by themselves, from the
 * armor they know each player wears. A light ends when its player is no longer a wearer in that world: after they take
 * a piece off, die, change dimension, or leave.
 */
public final class SuitLightTracker {
	private SuitLightTracker() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerLevel level : server.getAllLevels()) {
				update(level);
			}
		});
	}

	public static boolean wearsFullSuit(Player player) {
		return player.isAlive() && !player.isSpectator()
				&& player.getItemBySlot(EquipmentSlot.HEAD).is(RubyItems.RUBY_HELMET)
				&& player.getItemBySlot(EquipmentSlot.CHEST).is(RubyItems.RUBY_CHESTPLATE)
				&& player.getItemBySlot(EquipmentSlot.LEGS).is(RubyItems.RUBY_LEGGINGS)
				&& player.getItemBySlot(EquipmentSlot.FEET).is(RubyItems.RUBY_BOOTS);
	}

	/** Puts the world's suit lights where its wearers are now. Returns what changed, or null if nothing did. */
	public static SuitLights.Change update(Level level) {
		if (!(level.getLightEngine().getLayerListener(LightLayer.BLOCK) instanceof SuitLit engine)) {
			return null;
		}

		List<BlockPos> sources = new ArrayList<>();

		for (Player player : level.players()) {
			if (wearsFullSuit(player)) {
				sources.add(player.blockPosition());
			}
		}

		return engine.rubyGearSuitLights().update(level, sources);
	}
}
