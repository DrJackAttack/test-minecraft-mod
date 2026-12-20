package io.github.drjackattack.rubygear.test;

import static io.github.drjackattack.rubygear.test.InventoryView.slotCenterInWindow;
import static io.github.drjackattack.rubygear.test.InventoryView.slotOf;
import static io.github.drjackattack.rubygear.test.InventoryView.tooltipLine;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import io.github.drjackattack.rubygear.registry.RubyItems;

/**
 * Given a player has each piece of ruby gear and the netherite item of the same kind, all unenchanted, when the player
 * points at each item in the inventory, then each ruby item shows the same attack damage as its netherite counterpart.
 */
// Cites TOR-03-JwNxaWV
public class RubyGearAttackDamageClientGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		if (TestRun.current() != TestRun.DEVELOPMENT) {
			return;
		}

		Map<Item, Item> pairs = new LinkedHashMap<>();
		pairs.put(RubyItems.RUBY_SWORD, Items.NETHERITE_SWORD);
		pairs.put(RubyItems.RUBY_PICKAXE, Items.NETHERITE_PICKAXE);
		pairs.put(RubyItems.RUBY_AXE, Items.NETHERITE_AXE);
		pairs.put(RubyItems.RUBY_SHOVEL, Items.NETHERITE_SHOVEL);
		pairs.put(RubyItems.RUBY_HOE, Items.NETHERITE_HOE);
		List<Item> all = new ArrayList<>(pairs.keySet());
		all.addAll(pairs.values());

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();
			world.getServer().runCommand("gamemode survival @a");

			for (Item item : all) {
				world.getServer().runCommand("give @a " + BuiltInRegistries.ITEM.getKey(item));
			}

			context.waitFor(client -> all.stream()
					.allMatch(item -> client.player.getInventory().contains(new ItemStack(item))));
			context.getInput().pressKey(options -> options.keyInventory);
			context.waitForScreen(InventoryScreen.class);

			// The player points at each item in turn; the screen shows that item's tooltip.
			Map<Item, String> shown = new LinkedHashMap<>();

			for (Item item : all) {
				int slot = context.computeOnClient(client -> slotOf(client, item));
				double[] cursor = context.computeOnClient(client -> slotCenterInWindow(client, slot));
				context.getInput().setCursorPos(cursor[0], cursor[1]);
				context.waitTicks(2);
				String path = BuiltInRegistries.ITEM.getKey(item).getPath();
				context.takeScreenshot("tooltip-" + path);
				shown.put(item, context.computeOnClient(
						client -> tooltipLine(client, slot, "attribute.name.attack_damage")));
			}

			for (Map.Entry<Item, Item> pair : pairs.entrySet()) {
				String ruby = shown.get(pair.getKey());
				String netherite = shown.get(pair.getValue());
				String name = BuiltInRegistries.ITEM.getKey(pair.getKey()).getPath();
				StartupChecks.check(!ruby.isEmpty(), name + " shows no attack damage");
				StartupChecks.check(ruby.equals(netherite),
						name + " shows \"" + ruby + "\", its netherite counterpart \"" + netherite + "\"");
			}

			context.setScreen(() -> null);
		}
	}
}
