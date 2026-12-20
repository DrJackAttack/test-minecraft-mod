package io.github.drjackattack.rubygear.registry;

import java.util.function.Function;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTabOutput;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

import io.github.drjackattack.rubygear.RubyGear;

/** The mod's items. Their ids are permanent: a world that holds one loses it if its id changes. */
public final class RubyItems {
	public static final Item RUBY = register("ruby", Item::new, new Item.Properties());
	public static final Item RUBY_ORE = registerBlock(RubyBlocks.RUBY_ORE);
	public static final Item DEEPSLATE_RUBY_ORE = registerBlock(RubyBlocks.DEEPSLATE_RUBY_ORE);

	/** The items that repair ruby gear on an anvil. */
	public static final TagKey<Item> RUBY_TOOL_MATERIALS = TagKey.create(Registries.ITEM,
			RubyGear.id("ruby_tool_materials"));

	/**
	 * Ruby gear: netherite's tier, mining speed, and damage; gold's enchantability; diamond's durability. Not fire
	 * resistant, so it burns in lava.
	 */
	public static final ToolMaterial RUBY_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
			ToolMaterial.DIAMOND.durability(), ToolMaterial.NETHERITE.speed(),
			ToolMaterial.NETHERITE.attackDamageBonus(), ToolMaterial.GOLD.enchantmentValue(), RUBY_TOOL_MATERIALS);

	// Each uses the netherite item's own damage and speed baselines.
	public static final Item RUBY_SWORD = register("ruby_sword", Item::new,
			new Item.Properties().sword(RUBY_MATERIAL, 3.0F, -2.4F));
	public static final Item RUBY_SHOVEL = register("ruby_shovel", Item::new,
			new Item.Properties().shovel(RUBY_MATERIAL, 1.5F, -3.0F));
	public static final Item RUBY_PICKAXE = register("ruby_pickaxe", Item::new,
			new Item.Properties().pickaxe(RUBY_MATERIAL, 1.0F, -2.8F));
	public static final Item RUBY_AXE = register("ruby_axe", Item::new,
			new Item.Properties().axe(RUBY_MATERIAL, 5.0F, -3.0F));
	public static final Item RUBY_HOE = register("ruby_hoe", Item::new,
			new Item.Properties().hoe(RUBY_MATERIAL, -4.0F, 0.0F));

	/** The items that repair ruby armor on an anvil. The game keeps tool and armor repair in separate tags too. */
	public static final TagKey<Item> REPAIRS_RUBY_ARMOR = TagKey.create(Registries.ITEM,
			RubyGear.id("repairs_ruby_armor"));

	/** The textures shown on a player who wears ruby armor. */
	public static final ResourceKey<EquipmentAsset> RUBY_ARMOR_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID,
			RubyGear.id("ruby"));

	/**
	 * Ruby armor: netherite's protection, toughness, and knockback resistance; gold's enchantability; diamond's
	 * durability. Not fire resistant, so it burns in lava.
	 */
	public static final ArmorMaterial RUBY_ARMOR_MATERIAL = new ArmorMaterial(ArmorMaterials.DIAMOND.durability(),
			ArmorMaterials.NETHERITE.defense(), ArmorMaterials.GOLD.enchantmentValue(),
			SoundEvents.ARMOR_EQUIP_DIAMOND, ArmorMaterials.NETHERITE.toughness(),
			ArmorMaterials.NETHERITE.knockbackResistance(), REPAIRS_RUBY_ARMOR, RUBY_ARMOR_ASSET);

	public static final Item RUBY_HELMET = registerArmor("ruby_helmet", ArmorType.HELMET);
	public static final Item RUBY_CHESTPLATE = registerArmor("ruby_chestplate", ArmorType.CHESTPLATE);
	public static final Item RUBY_LEGGINGS = registerArmor("ruby_leggings", ArmorType.LEGGINGS);
	public static final Item RUBY_BOOTS = registerArmor("ruby_boots", ArmorType.BOOTS);

	private RubyItems() {
	}

	/** Registers the items and puts them in the creative menu beside their diamond counterparts. */
	public static void register() {
		// Every tab that holds a diamond item holds its ruby counterpart right after it.
		CreativeModeTabEvents.MODIFY_OUTPUT_ALL.register((tab, output) -> {
			insertAfterIfPresent(output, Items.DIAMOND, RUBY);
			insertAfterIfPresent(output, Items.DIAMOND_ORE, RUBY_ORE);
			insertAfterIfPresent(output, Items.DEEPSLATE_DIAMOND_ORE, DEEPSLATE_RUBY_ORE);
			insertAfterIfPresent(output, Items.DIAMOND_SWORD, RUBY_SWORD);
			insertAfterIfPresent(output, Items.DIAMOND_SHOVEL, RUBY_SHOVEL);
			insertAfterIfPresent(output, Items.DIAMOND_PICKAXE, RUBY_PICKAXE);
			insertAfterIfPresent(output, Items.DIAMOND_AXE, RUBY_AXE);
			insertAfterIfPresent(output, Items.DIAMOND_HOE, RUBY_HOE);
			insertAfterIfPresent(output, Items.DIAMOND_HELMET, RUBY_HELMET);
			insertAfterIfPresent(output, Items.DIAMOND_CHESTPLATE, RUBY_CHESTPLATE);
			insertAfterIfPresent(output, Items.DIAMOND_LEGGINGS, RUBY_LEGGINGS);
			insertAfterIfPresent(output, Items.DIAMOND_BOOTS, RUBY_BOOTS);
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

	private static Item registerArmor(String name, ArmorType type) {
		return register(name, Item::new, new Item.Properties().humanoidArmor(RUBY_ARMOR_MATERIAL, type));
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
