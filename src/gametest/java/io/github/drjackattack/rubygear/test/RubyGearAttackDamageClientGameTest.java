package io.github.drjackattack.rubygear.test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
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
	/** The survival inventory's size and its slot positions, from the game's own inventory screen layout. */
	private static final int IMAGE_WIDTH = 176;
	private static final int IMAGE_HEIGHT = 166;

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
				shown.put(item, context.computeOnClient(client -> attackDamageLine(client, slot)));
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

	private static int slotOf(Minecraft client, Item item) {
		for (int i = 0; i < 36; i++) {
			if (client.player.getInventory().getItem(i).is(item)) {
				return i;
			}
		}

		throw new AssertionError("The inventory holds no " + BuiltInRegistries.ITEM.getKey(item));
	}

	/** The centre of an inventory slot on the open inventory screen, in window pixels. */
	private static double[] slotCenterInWindow(Minecraft client, int slot) {
		int left = (client.getWindow().getGuiScaledWidth() - IMAGE_WIDTH) / 2;
		int top = (client.getWindow().getGuiScaledHeight() - IMAGE_HEIGHT) / 2;
		int x = 8 + (slot % 9) * 18 + 8;
		int y = slot < 9 ? 142 + 8 : 84 + (slot / 9 - 1) * 18 + 8;
		double scale = client.getWindow().getGuiScale();
		return new double[] {(left + x) * scale, (top + y) * scale};
	}

	/** The attack damage line of the tooltip the screen builds for the item in that slot. */
	private static String attackDamageLine(Minecraft client, int slot) {
		ItemStack stack = client.player.getInventory().getItem(slot);
		String attackDamage = Component.translatable("attribute.name.attack_damage").getString();

		for (Component line : Screen.getTooltipFromItem(client, stack)) {
			String text = line.getString();

			if (text.contains(attackDamage)) {
				return text.strip();
			}
		}

		return "";
	}
}
