package io.github.drjackattack.rubygear.client;

import java.util.concurrent.CompletableFuture;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientLoginNetworking;
import net.fabricmc.fabric.api.networking.v1.FriendlyByteBufs;

import io.github.drjackattack.rubygear.network.ModPresenceCheck;

/** Starts the parts of the mod that only a game client has. */
public class RubyGearClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		SuitLightView.register();

		// Any answer tells the server that this game has Ruby Gear.
		ClientLoginNetworking.registerGlobalReceiver(ModPresenceCheck.CHANNEL,
				(client, listener, buf, callbacks) -> CompletableFuture.completedFuture(FriendlyByteBufs.empty()));
	}
}
