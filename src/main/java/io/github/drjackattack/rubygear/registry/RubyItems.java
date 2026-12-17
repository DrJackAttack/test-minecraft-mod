package io.github.drjackattack.rubygear.registry;

import java.util.function.Function;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTabOutput;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

import io.github.drjackattack.rubygear.RubyGear;

/** The mod's items. Their ids are permanent: a world that holds one loses it if its id changes. */
public final class RubyItems {
	public static final Item RUBY = register("ruby", Item::new, new Item.Properties());
	public static final Item RUBY_ORE = registerBlock(RubyBlocks.RUBY_ORE);
	public static final Item DEEPSLATE_RUBY_ORE = registerBlock(RubyBlocks.DEEPSLATE_RUBY_ORE);

	private RubyItems() {
	}

	/** Registers the items and puts them in the creative menu beside their diamond counterparts. */
	public static void register() {
		// Every tab that holds a diamond item holds its ruby counterpart right after it.
		CreativeModeTabEvents.MODIFY_OUTPUT_ALL.register((tab, output) -> {
			insertAfterIfPresent(output, Items.DIAMOND, RUBY);
			insertAfterIfPresent(output, Items.DIAMOND_ORE, RUBY_ORE);
			insertAfterIfPresent(output, Items.DEEPSLATE_DIAMOND_ORE, DEEPSLATE_RUBY_ORE);
		});
	}

	private static void insertAfterIfPresent(FabricCreativeModeTabOutput output, Item anchor, ItemLike added) {
		if (output.getDisplayStacks().stream().anyMatch(stack -> stack.getItem() == anchor)) {
			output.insertAfter(anchor, added);
		}
	}

	private static Item registerBlock(Block block) {
		ResourceKey<Block> blockKey = BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow();
		return register(blockKey.identifier().getPath(), properties -> new BlockItem(block, properties),
				new Item.Properties().useBlockDescriptionPrefix());
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, RubyGear.id(name));
		Item item = factory.apply(properties.setId(key));

		if (item instanceof BlockItem blockItem) {
			blockItem.registerBlocks(Item.BY_BLOCK, item);
		}

		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}
}
