package io.github.drjackattack.rubygear.test;

import java.util.LinkedHashMap;
import java.util.Map;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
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
	private static final String MISSING_TEXTURE = "minecraft:missingno";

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

	private static ItemStack inventoryStack(Minecraft client, Item item) {
		for (int i = 0; i < client.player.getInventory().getContainerSize(); i++) {
			ItemStack stack = client.player.getInventory().getItem(i);

			if (stack.is(item)) {
				return stack;
			}
		}

		throw new AssertionError("The inventory holds no " + BuiltInRegistries.ITEM.getKey(item));
	}

	/** Checks that the item's model in this view draws the mod's own texture for it. */
	private static void checkOwnTexture(Minecraft client, ItemStack stack, ItemDisplayContext view, String where) {
		ItemStackRenderState state = new ItemStackRenderState();
		client.getItemModelResolver().updateForTopItem(state, stack, view, client.level, client.player, 0);
		Material.Baked particle = state.pickParticleMaterial(RandomSource.create(0));
		StartupChecks.check(particle != null, where + ": no model");
		String texture = particle.sprite().contents().name().toString();
		String own = "rubygear:item/" + BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
		StartupChecks.check(!texture.equals(MISSING_TEXTURE), where + " shows the missing-texture pattern");
		StartupChecks.check(texture.equals(own), where + " shows " + texture + ", not its own texture " + own);
	}
}
