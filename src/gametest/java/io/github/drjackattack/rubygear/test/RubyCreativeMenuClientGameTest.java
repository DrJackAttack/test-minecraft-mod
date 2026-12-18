package io.github.drjackattack.rubygear.test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import io.github.drjackattack.rubygear.registry.RubyItems;

/**
 * Given a player in a creative world, when the player opens the creative menu, then the Ruby is in every tab that holds
 * the Diamond, and both versions of ruby ore are in every tab that holds diamond ore.
 */
// Cites TOR-02-VQFBZzT
public class RubyCreativeMenuClientGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		if (TestRun.current() != TestRun.DEVELOPMENT) {
			return;
		}

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();
			world.getServer().runCommand("gamemode creative @a");
			context.waitTicks(5);

			context.getInput().pressKey(options -> options.keyInventory);
			context.waitForScreen(CreativeModeInventoryScreen.class);
			context.takeScreenshot("creative-menu");

			List<String> missing = context.computeOnClient(client -> {
				List<String> problems = new ArrayList<>();
				int tabsWithDiamond = 0;
				int tabsWithDiamondOre = 0;

				for (CreativeModeTab tab : CreativeModeTabs.allTabs()) {
					Collection<ItemStack> items = tab.getType() == CreativeModeTab.Type.SEARCH
							? tab.getSearchTabDisplayItems() : tab.getDisplayItems();
					String name = tab.getDisplayName().getString();

					if (holds(items, Items.DIAMOND)) {
						tabsWithDiamond++;
						requireIn(items, RubyItems.RUBY, "the Ruby", name, problems);
					}

					if (holds(items, Items.DIAMOND_ORE) || holds(items, Items.DEEPSLATE_DIAMOND_ORE)) {
						tabsWithDiamondOre++;
						requireIn(items, RubyItems.RUBY_ORE, "Ruby Ore", name, problems);
						requireIn(items, RubyItems.DEEPSLATE_RUBY_ORE, "Deepslate Ruby Ore", name, problems);
					}
				}

				if (tabsWithDiamond == 0 || tabsWithDiamondOre == 0) {
					problems.add("the creative menu shows no Diamond or no diamond ore at all");
				}

				return problems;
			});

			StartupChecks.check(missing.isEmpty(), "Creative menu: " + String.join("; ", missing));
			context.setScreen(() -> null);
		}
	}

	private static boolean holds(Collection<ItemStack> items, Item item) {
		return items.stream().anyMatch(stack -> stack.is(item));
	}

	private static void requireIn(Collection<ItemStack> items, Item item, String itemName, String tabName,
			List<String> problems) {
		if (!holds(items, item)) {
			problems.add(itemName + " is missing from the " + tabName + " tab");
		}
	}
}
