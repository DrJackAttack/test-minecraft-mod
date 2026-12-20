package io.github.drjackattack.rubygear.test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EnchantingTableBlock;

/** What the server tests set up in their test area and read off items. */
final class TestArea {
	private TestArea() {
	}

	/** Puts a stone floor under the test area, at height 1. */
	static void floor(GameTestHelper helper) {
		for (int x = 0; x < 8; x++) {
			for (int z = 0; z < 8; z++) {
				helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
			}
		}
	}

	/**
	 * A player enchants each item that many times at an enchanting table with 15 bookshelves, always taking the highest
	 * offer. Returns the average total of enchantment levels on each item.
	 */
	static Map<Item, Double> averageEnchantmentLevels(GameTestHelper helper, List<Item> items, int times) {
		BlockPos table = new BlockPos(3, 1, 3);
		helper.setBlock(table.below(), Blocks.STONE);
		helper.setBlock(table, Blocks.ENCHANTING_TABLE);
		int shelves = 0;

		for (BlockPos offset : EnchantingTableBlock.BOOKSHELF_OFFSETS) {
			if (shelves < 15) {
				helper.setBlock(table.offset(offset), Blocks.BOOKSHELF);
				shelves++;
			}
		}

		TestPlayer tester = TestPlayer.join(helper, table.west());
		ServerPlayer player = tester.player();
		TestPlayer.useBlock(helper, player, table);
		helper.assertTrue(player.containerMenu instanceof EnchantmentMenu, "Using the enchanting table opened nothing");

		Map<Item, Double> average = new LinkedHashMap<>();

		for (Item item : items) {
			long total = 0;

			for (int i = 0; i < times; i++) {
				player.setExperienceLevels(30);
				TestPlayer.put(player, 0, new ItemStack(item));
				TestPlayer.put(player, 1, new ItemStack(Items.LAPIS_LAZULI, 3));
				EnchantmentMenu menu = (EnchantmentMenu) player.containerMenu;
				helper.assertTrue(menu.costs[2] == 30,
						"With 15 bookshelves the highest offer for " + name(item) + " is level " + menu.costs[2]);
				helper.assertTrue(menu.clickMenuButton(player, 2), "The highest offer for " + name(item)
						+ " could not be taken");
				ItemStack enchanted = TestPlayer.take(player, 0);
				TestPlayer.take(player, 1);
				total += totalLevels(enchanted.getEnchantments());
			}

			average.put(item, total / (double) times);
		}

		TestPlayer.leave(helper, player);
		return average;
	}

	static int totalLevels(ItemEnchantments enchantments) {
		int total = 0;

		for (Holder<Enchantment> enchantment : enchantments.keySet()) {
			total += enchantments.getLevel(enchantment);
		}

		return total;
	}

	static String name(Item item) {
		return new ItemStack(item).getHoverName().getString();
	}

	/** A map in the order written: a key, its value, the next key, and so on. */
	@SuppressWarnings("unchecked")
	static <K, V> Map<K, V> pairs(Object... keysAndValues) {
		Map<K, V> map = new LinkedHashMap<>();

		for (int i = 0; i < keysAndValues.length; i += 2) {
			map.put((K) keysAndValues[i], (V) keysAndValues[i + 1]);
		}

		return map;
	}
}
