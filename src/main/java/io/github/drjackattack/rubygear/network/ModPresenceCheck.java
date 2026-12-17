package io.github.drjackattack.rubygear.network;

import net.fabricmc.fabric.api.networking.v1.FriendlyByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerLoginConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerLoginNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import io.github.drjackattack.rubygear.RubyGear;

/**
 * Turns away players whose game does not have Ruby Gear.
 *
 * <p>The server asks every joining game a question that only Ruby Gear answers. It asks during login,
 * which comes before Fabric compares the two sides' blocks and items, so the player sees this message
 * and not Fabric's general one.
 */
public final class ModPresenceCheck {
	public static final Identifier CHANNEL = RubyGear.id("presence");

	private ModPresenceCheck() {
	}

	public static void register() {
		ServerLoginConnectionEvents.QUERY_START.register((listener, server, sender, synchronizer) ->
				sender.sendPacket(CHANNEL, FriendlyByteBufs.empty()));

		ServerLoginNetworking.registerGlobalReceiver(CHANNEL,
				(server, listener, understood, buf, synchronizer, sender) -> {
					if (!understood) {
						RubyGear.LOGGER.info("{} turned away a player whose game does not have it", RubyGear.MOD_NAME);
						listener.disconnect(missingModMessage());
					}
				});
	}

	// Plain text, not a translation key: a game without the mod has none of its translations.
	private static Component missingModMessage() {
		return Component.literal(("%1$s is missing from your game. Install %1$s %2$s in your mods folder, "
				+ "next to Fabric API, then join again.").formatted(RubyGear.MOD_NAME, RubyGear.version()));
	}
}
