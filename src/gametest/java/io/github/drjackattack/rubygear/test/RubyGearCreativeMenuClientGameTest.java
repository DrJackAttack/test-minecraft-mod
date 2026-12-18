package io.github.drjackattack.rubygear.test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import io.github.drjackattack.rubygear.registry.RubyItems;

/**
 * Given a player is in a creative world, when the player opens the creative menu, then each piece of ruby gear is in
 * every tab that holds the diamond item of the same kind.
 */
// Cites TOR-03-c4PYYXY
public class RubyGearCreativeMenuClientGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		if (TestRun.current() != TestRun.DEVELOPMENT) {
			return;
		}

		Map<Item, Item> diamondCounterpart = new LinkedHashMap<>();
		diamondCounterpart.put(RubyItems.RUBY_SWORD, Items.DIAMOND_SWORD);
		diamondCounterpart.put(RubyItems.RUBY_PICKAXE, Items.DIAMOND_PICKAXE);
		diamondCounterpart.put(RubyItems.RUBY_AXE, Items.DIAMOND_AXE);
		diamondCounterpart.put(RubyItems.RUBY_SHOVEL, Items.DIAMOND_SHOVEL);
		diamondCounterpart.put(RubyItems.RUBY_HOE, Items.DIAMOND_HOE);

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();
			world.getServer().runCommand("gamemode creative @a");
			context.waitTicks(5);

			context.getInput().pressKey(options -> options.keyInventory);
			context.waitForScreen(CreativeModeInventoryScreen.class);
			context.takeScreenshot("creative-menu-ruby-gear");

			List<String> problems = context.computeOnClient(client -> {
				List<String> found = new ArrayList<>();

				for (Map.Entry<Item, Item> entry : diamondCounterpart.entrySet()) {
					int tabsWithDiamond = 0;

					for (CreativeModeTab tab : CreativeModeTabs.allTabs()) {
						Collection<ItemStack> items = tab.getType() == CreativeModeTab.Type.SEARCH
								? tab.getSearchTabDisplayItems() : tab.getDisplayItems();

						if (holds(items, entry.getValue())) {
							tabsWithDiamond++;

							if (!holds(items, entry.getKey())) {
								found.add(BuiltInRegistries.ITEM.getKey(entry.getKey()) + " is missing from the "
										+ tab.getDisplayName().getString() + " tab");
							}
						}
					}

					if (tabsWithDiamond == 0) {
						found.add("no tab holds " + BuiltInRegistries.ITEM.getKey(entry.getValue()));
					}
				}

				return found;
			});

			StartupChecks.check(problems.isEmpty(), "Creative menu: " + String.join("; ", problems));
			context.setScreen(() -> null);
		}
	}

	private static boolean holds(Collection<ItemStack> items, Item item) {
		return items.stream().anyMatch(stack -> stack.is(item));
	}
}
