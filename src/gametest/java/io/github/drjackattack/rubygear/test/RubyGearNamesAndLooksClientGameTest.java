package io.github.drjackattack.rubygear.test;

import static io.github.drjackattack.rubygear.test.InventoryView.checkOwnTexture;
import static io.github.drjackattack.rubygear.test.InventoryView.inventoryStack;

import java.util.LinkedHashMap;
import java.util.Map;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import io.github.drjackattack.rubygear.registry.RubyItems;

/**
 * Given the game language is English, when the player looks at each piece of ruby gear in the inventory and in the
 * hand, then each shows its English name and its own texture, not the game's missing-texture pattern.
 */
// Cites TOR-03-9PbcFtd
public class RubyGearNamesAndLooksClientGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		if (TestRun.current() != TestRun.DEVELOPMENT) {
			return;
		}

		Map<Item, String> names = new LinkedHashMap<>();
		names.put(RubyItems.RUBY_SWORD, "Ruby Sword");
		names.put(RubyItems.RUBY_PICKAXE, "Ruby Pickaxe");
		names.put(RubyItems.RUBY_AXE, "Ruby Axe");
		names.put(RubyItems.RUBY_SHOVEL, "Ruby Shovel");
		names.put(RubyItems.RUBY_HOE, "Ruby Hoe");

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();
			String language = context.computeOnClient(client -> client.getLanguageManager().getSelected());
			StartupChecks.check(language.equals("en_us"), "The game language is " + language + ", not English");
			world.getServer().runCommand("gamemode survival @a");
			world.getServer().runCommand("time set day");

			for (Item item : names.keySet()) {
				world.getServer().runCommand("give @a " + BuiltInRegistries.ITEM.getKey(item));
			}

			context.waitFor(client -> names.keySet().stream()
					.allMatch(item -> client.player.getInventory().contains(new ItemStack(item))));

			// In the inventory: the name the player sees and the texture the inventory model draws.
			context.runOnClient(client -> {
				for (Map.Entry<Item, String> entry : names.entrySet()) {
					ItemStack stack = inventoryStack(client, entry.getKey());
					String shown = stack.getHoverName().getString();
					StartupChecks.check(shown.equals(entry.getValue()),
							"The inventory names " + entry.getValue() + " \"" + shown + "\"");
					checkOwnTexture(client, stack, ItemDisplayContext.GUI, entry.getValue() + " in the inventory");
				}
			});
			context.getInput().pressKey(options -> options.keyInventory);
			context.waitForScreen(InventoryScreen.class);
			context.takeScreenshot("ruby-gear-in-inventory");
			context.setScreen(() -> null);

			// In the hand: each piece held in turn, and the texture the first-person model draws.
			for (int slot = 0; slot < names.size(); slot++) {
				int selected = slot;
				context.runOnClient(client -> client.player.getInventory().setSelectedSlot(selected));
				context.waitTicks(10);
				String name = context.computeOnClient(client -> {
					ItemStack held = client.player.getMainHandItem();
					String shown = held.getHoverName().getString();
					StartupChecks.check(names.containsKey(held.getItem()), "The player holds " + held);
					checkOwnTexture(client, held, ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, shown + " in the hand");
					return BuiltInRegistries.ITEM.getKey(held.getItem()).getPath();
				});
				context.takeScreenshot(name + "-in-hand");
			}
		}
	}
}
