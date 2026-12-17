package io.github.drjackattack.rubygear.registry;

import java.util.function.Function;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

import io.github.drjackattack.rubygear.RubyGear;

/**
 * The mod's blocks. Their ids are permanent: a world that holds one loses it if its id changes.
 *
 * <p>Both ores copy diamond ore: the same hardness, the same 3 to 7 experience, and nothing drops without the right
 * tool. Which tool is right, and what drops, is in the block tags and loot tables under {@code data/}.
 */
public final class RubyBlocks {
	public static final Block RUBY_ORE = register("ruby_ore",
			properties -> new DropExperienceBlock(UniformInt.of(3, 7), properties),
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.STONE)
					.instrument(NoteBlockInstrument.BASEDRUM)
					.requiresCorrectToolForDrops()
					.strength(3.0F, 3.0F));

	public static final Block DEEPSLATE_RUBY_ORE = register("deepslate_ruby_ore",
			properties -> new DropExperienceBlock(UniformInt.of(3, 7), properties),
			BlockBehaviour.Properties.ofLegacyCopy(RUBY_ORE)
					.mapColor(MapColor.DEEPSLATE)
					.strength(4.5F, 3.0F)
					.sound(BlockSoundSets.DEEPSLATE));

	private RubyBlocks() {
	}

	/** Loads this class, which registers the blocks. */
	public static void register() {
		RubyGear.LOGGER.debug("Registered blocks {} and {}", key(RUBY_ORE), key(DEEPSLATE_RUBY_ORE));
	}

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory,
			BlockBehaviour.Properties properties) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, RubyGear.id(name));
		return Blocks.register(key, factory, properties);
	}

	private static Object key(Block block) {
		return BuiltInRegistries.BLOCK.getKey(block);
	}
}
