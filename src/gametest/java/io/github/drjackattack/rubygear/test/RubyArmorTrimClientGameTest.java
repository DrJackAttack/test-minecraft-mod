package io.github.drjackattack.rubygear.test;

import static io.github.drjackattack.rubygear.test.InventoryView.checkOwnTexture;
import static io.github.drjackattack.rubygear.test.InventoryView.inventoryStack;

import java.util.List;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.SmithingScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.minecraft.world.item.equipment.trim.TrimPatterns;

import io.github.drjackattack.rubygear.RubyGear;
import io.github.drjackattack.rubygear.registry.RubyItems;

/**
 * Given a player at a smithing table has each piece of ruby armor, an armor trim template, and a material the game
 * accepts for trims, when the player applies the trim to each piece, then each piece carries the chosen trim, and the
 * trim shows on the piece when it is worn.
 */
// Cites TOR-05-ee0SfIe
public class RubyArmorTrimClientGameTest implements FabricClientGameTest {
	private static final BlockPos SMITHING_TABLE = new BlockPos(2, -60, 0);
	/** The smithing table screen's slots; the player's own start after the result. */
	private static final int TEMPLATE = 0;
	private static final int BASE = 1;
	private static final int ADDITION = 2;
	private static final int RESULT = 3;
	/** The fewest emerald pixels a trim adds to the picture of a worn piece. */
	private static final int TRIM_PIXELS = 30;

	@Override
	public void runTest(ClientGameTestContext context) {
		if (TestRun.current() != TestRun.DEVELOPMENT) {
			return;
		}

		List<Item> armor = List.of(RubyItems.RUBY_HELMET, RubyItems.RUBY_CHESTPLATE, RubyItems.RUBY_LEGGINGS,
				RubyItems.RUBY_BOOTS);
		String[] places = {"head", "chest", "legs", "feet"};

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();
			world.getServer().runCommand("gamemode survival @a");
			world.getServer().runCommand("tp @a 0.5 -60 0.5 -90 0");
			world.getServer().runCommand("setblock 2 -60 0 smithing_table");

			for (Item item : armor) {
				world.getServer().runCommand("give @a " + BuiltInRegistries.ITEM.getKey(item));
			}

			world.getServer().runCommand("give @a coast_armor_trim_smithing_template 4");
			world.getServer().runCommand("give @a emerald 4");
			context.waitFor(client -> client.player.getInventory().contains(new ItemStack(Items.EMERALD)));

			Hands.open(context, SMITHING_TABLE, SmithingScreen.class);
			Hands.moveStack(context,
					Hands.slotWith(context, RESULT + 1, Items.COAST_ARMOR_TRIM_SMITHING_TEMPLATE), TEMPLATE);
			Hands.moveStack(context, Hands.slotWith(context, RESULT + 1, Items.EMERALD), ADDITION);

			for (Item item : armor) {
				Hands.moveStack(context, Hands.slotWith(context, RESULT + 1, item), BASE);
				StartupChecks.check(Hands.slotWith(context, RESULT, item) == RESULT, "No trimmed piece is offered");
				context.takeScreenshot("trimming-" + BuiltInRegistries.ITEM.getKey(item).getPath());
				Hands.moveToHotbar(context, RESULT);
			}

			Hands.closeScreen(context);

			context.runOnClient(client -> {
				for (Item item : armor) {
					ItemStack stack = inventoryStack(client, item);
					ArmorTrim trim = stack.get(DataComponents.TRIM);
					StartupChecks.check(trim != null && trim.pattern().is(TrimPatterns.COAST)
							&& trim.material().is(TrimMaterials.EMERALD),
							stack.getHoverName().getString() + " carries the trim " + trim);
					checkOwnTexture(client, stack, ItemDisplayContext.GUI, "the trimmed " + item);
				}
			});
			context.getInput().pressKey(options -> options.keyInventory);
			context.waitForScreen(InventoryScreen.class);
			context.waitTicks(5);
			WornLooks.Colors inventory = WornLooks.count(context.takeScreenshot("trimmed-ruby-armor-in-inventory"));
			StartupChecks.check(inventory.missing() == 0,
					"The inventory shows the missing-texture pattern: " + inventory);
			context.setScreen(() -> null);

			// Worn: each piece untrimmed, then the trimmed one, seen from the front, with the table out of the way.
			world.getServer().runCommand("setblock 2 -60 0 air");
			WornLooks.stage(context, world);
			WornLooks.showFromFront(context);

			for (int i = 0; i < armor.size(); i++) {
				Item item = armor.get(i);
				String path = BuiltInRegistries.ITEM.getKey(item).getPath();
				String slot = "item replace entity @a armor." + places[i] + " with ";
				context.runOnClient(client -> client.player.getInventory().setSelectedSlot(8));
				world.getServer().runCommand(slot + "rubygear:" + path);
				context.waitTicks(10);
				WornLooks.Colors plain = WornLooks.look(context, "untrimmed-" + path);
				world.getServer().runCommand(slot + "air");
				context.waitTicks(10);
				WornLooks.putOn(context, item);
				WornLooks.Colors trimmed = WornLooks.look(context, "trimmed-" + path);
				RubyGear.LOGGER.info("Trim test: {} untrimmed {}, trimmed {}", path, plain, trimmed);
				StartupChecks.check(trimmed.emerald() >= plain.emerald() + TRIM_PIXELS,
						"The trim does not show on the worn " + path + ": " + trimmed + ", untrimmed " + plain);
				StartupChecks.check(trimmed.missing() <= plain.missing(),
						"The trimmed " + path + " shows the missing-texture pattern: " + trimmed);
				world.getServer().runCommand(slot + "air");
				context.waitTicks(10);
			}

			WornLooks.showNormal(context);
		}
	}
}
