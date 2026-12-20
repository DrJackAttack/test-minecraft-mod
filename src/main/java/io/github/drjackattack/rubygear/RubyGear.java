package io.github.drjackattack.rubygear;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.github.drjackattack.rubygear.light.SuitLightTracker;
import io.github.drjackattack.rubygear.network.ModPresenceCheck;
import io.github.drjackattack.rubygear.registry.RubyBlocks;
import io.github.drjackattack.rubygear.registry.RubyItems;
import io.github.drjackattack.rubygear.registry.RubyWorldGen;

/** Starts the mod on both the game client and the server. */
public class RubyGear implements ModInitializer {
	public static final String MOD_ID = "rubygear";
	public static final String MOD_NAME = "Ruby Gear";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// Must stay the first line the mod logs.
		LOGGER.info("{} v{} starting", MOD_NAME, version());

		ModPresenceCheck.register();
		RubyBlocks.register();
		RubyItems.register();
		RubyWorldGen.register();
		SuitLightTracker.register();
	}

	/** The version of the running mod, as Fabric Loader reports it. */
	public static String version() {
		return FabricLoader.getInstance().getModContainer(MOD_ID).orElseThrow()
				.getMetadata().getVersion().getFriendlyString();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
