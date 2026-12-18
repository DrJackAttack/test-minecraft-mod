package io.github.drjackattack.rubygear.registry;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import io.github.drjackattack.rubygear.RubyGear;

/**
 * Adds ruby ore to Overworld terrain as it is generated. How big a vein is, how many there are, and at what heights,
 * is in {@code data/rubygear/worldgen/}. Terrain that already exists is never changed.
 */
public final class RubyWorldGen {
	public static final ResourceKey<PlacedFeature> ORE_RUBY =
			ResourceKey.create(Registries.PLACED_FEATURE, RubyGear.id("ore_ruby"));

	private RubyWorldGen() {
	}

	public static void register() {
		BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES,
				ORE_RUBY);
	}
}
