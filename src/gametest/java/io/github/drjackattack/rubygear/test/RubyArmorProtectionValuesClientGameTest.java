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
 * Given a player has each piece of ruby armor and the netherite piece of the same kind, all unenchanted, when the
 * player points at each piece in the inventory, then each ruby piece shows the same armor, toughness, and knockback
 * resistance values as its netherite counterpart.
 */
// Cites TOR-05-aPyLOtu
public class RubyArmorProtectionValuesClientGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		if (TestRun.current() != TestRun.DEVELOPMENT) {
			return;
		}

		Map<Item, Item> pairs = new LinkedHashMap<>();
		pairs.put(RubyItems.RUBY_HELMET, Items.NETHERITE_HELMET);
		pairs.put(RubyItems.RUBY_CHESTPLATE, Items.NETHERITE_CHESTPLATE);
		pairs.put(RubyItems.RUBY_LEGGINGS, Items.NETHERITE_LEGGINGS);
		pairs.put(RubyItems.RUBY_BOOTS, Items.NETHERITE_BOOTS);
		List<Item> all = new ArrayList<>(pairs.keySet());
		all.addAll(pairs.values());
		List<String> attributes = List.of("attribute.name.armor", "attribute.name.armor_toughness",
				"attribute.name.knockback_resistance");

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

			// The player points at each piece in turn; the screen shows that piece's tooltip.
			Map<Item, List<String>> shown = new LinkedHashMap<>();

			for (Item item : all) {
				int slot = context.computeOnClient(client -> slotOf(client, item));
				double[] cursor = context.computeOnClient(client -> slotCenterInWindow(client, slot));
				context.getInput().setCursorPos(cursor[0], cursor[1]);
				context.waitTicks(2);
				context.takeScreenshot("tooltip-" + BuiltInRegistries.ITEM.getKey(item).getPath());
				shown.put(item, context.computeOnClient(client -> attributes.stream()
						.map(attribute -> tooltipLine(client, slot, attribute))
						.toList()));
			}

			for (Map.Entry<Item, Item> pair : pairs.entrySet()) {
				List<String> ruby = shown.get(pair.getKey());
				List<String> netherite = shown.get(pair.getValue());
				String name = BuiltInRegistries.ITEM.getKey(pair.getKey()).getPath();
				StartupChecks.check(ruby.stream().noneMatch(String::isEmpty),
						name + " does not show all of armor, toughness, and knockback resistance: " + ruby);
				StartupChecks.check(ruby.equals(netherite),
						name + " shows " + ruby + ", its netherite counterpart " + netherite);
			}

			context.setScreen(() -> null);
		}
	}
}
