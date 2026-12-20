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

import io.github.drjackattack.rubygear.RubyGear;
import io.github.drjackattack.rubygear.registry.RubyItems;

/**
 * Given the game language is English, when the player looks at each piece of ruby armor in the inventory, and at
 * themselves wearing it, then each shows its English name and its own texture in both places, not the game's
 * missing-texture pattern.
 */
// Cites TOR-05-Ib7KvMZ
public class RubyArmorNamesAndLooksClientGameTest implements FabricClientGameTest {
	/** The fewest ruby pixels a worn piece adds to the picture. The smallest piece, the boots, adds far more. */
	private static final int WORN_PIECE_PIXELS = 200;

	@Override
	public void runTest(ClientGameTestContext context) {
		if (TestRun.current() != TestRun.DEVELOPMENT) {
			return;
		}

		Map<Item, String> names = new LinkedHashMap<>();
		names.put(RubyItems.RUBY_HELMET, "Ruby Helmet");
		names.put(RubyItems.RUBY_CHESTPLATE, "Ruby Chestplate");
		names.put(RubyItems.RUBY_LEGGINGS, "Ruby Leggings");
		names.put(RubyItems.RUBY_BOOTS, "Ruby Boots");

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();
			String language = context.computeOnClient(client -> client.getLanguageManager().getSelected());
			StartupChecks.check(language.equals("en_us"), "The game language is " + language + ", not English");
			WornLooks.stage(context, world);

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
			context.takeScreenshot("ruby-armor-in-inventory");
			context.setScreen(() -> null);

			// Worn: each piece alone on the player, seen from the front, against the same view with nothing on.
			context.runOnClient(client -> client.player.getInventory().setSelectedSlot(8));
			WornLooks.showFromFront(context);
			WornLooks.Colors bare = WornLooks.look(context, "ruby-armor-worn-nothing");
			String[] places = {"head", "chest", "legs", "feet"};
			int place = 0;

			for (Map.Entry<Item, String> entry : names.entrySet()) {
				String path = BuiltInRegistries.ITEM.getKey(entry.getKey()).getPath();
				context.runOnClient(client -> client.player.getInventory().setSelectedSlot(8));
				WornLooks.putOn(context, entry.getKey());
				WornLooks.Colors worn = WornLooks.look(context, "worn-" + path);
				RubyGear.LOGGER.info("Worn looks test: {} {}, nothing {}", path, worn, bare);
				StartupChecks.check(worn.ruby() >= bare.ruby() + WORN_PIECE_PIXELS,
						"Worn, the " + entry.getValue() + " does not show its texture: " + worn + ", before " + bare);
				StartupChecks.check(worn.missing() <= bare.missing(),
						"Worn, the " + entry.getValue() + " shows the missing-texture pattern: " + worn);
				world.getServer().runCommand("item replace entity @a armor." + places[place++] + " with air");
				context.waitTicks(10);
			}

			WornLooks.showNormal(context);
		}
	}
}
