package io.github.drjackattack.rubygear.test;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** What a player sees of the items in their inventory: the item, its texture, its place on screen, and its tooltip. */
final class InventoryView {
	private static final String MISSING_TEXTURE = "minecraft:missingno";
	/** The survival inventory's size and its slot positions, from the game's own inventory screen layout. */
	private static final int IMAGE_WIDTH = 176;
	private static final int IMAGE_HEIGHT = 166;

	private InventoryView() {
	}

	static ItemStack inventoryStack(Minecraft client, Item item) {
		for (int i = 0; i < client.player.getInventory().getContainerSize(); i++) {
			ItemStack stack = client.player.getInventory().getItem(i);

			if (stack.is(item)) {
				return stack;
			}
		}

		throw new AssertionError("The inventory holds no " + BuiltInRegistries.ITEM.getKey(item));
	}

	/** Checks that the item's model in this view draws the mod's own texture for it. */
	static void checkOwnTexture(Minecraft client, ItemStack stack, ItemDisplayContext view, String where) {
		ItemStackRenderState state = new ItemStackRenderState();
		client.getItemModelResolver().updateForTopItem(state, stack, view, client.level, client.player, 0);
		Material.Baked particle = state.pickParticleMaterial(RandomSource.create(0));
		StartupChecks.check(particle != null, where + ": no model");
		String texture = particle.sprite().contents().name().toString();
		String own = "rubygear:item/" + BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
		StartupChecks.check(!texture.equals(MISSING_TEXTURE), where + " shows the missing-texture pattern");
		StartupChecks.check(texture.equals(own), where + " shows " + texture + ", not its own texture " + own);
	}

	/** The slot of the player's hotbar or main inventory that holds the item. */
	static int slotOf(Minecraft client, Item item) {
		for (int i = 0; i < 36; i++) {
			if (client.player.getInventory().getItem(i).is(item)) {
				return i;
			}
		}

		throw new AssertionError("The inventory holds no " + BuiltInRegistries.ITEM.getKey(item));
	}

	/** The centre of an inventory slot on the open inventory screen, in window pixels. */
	static double[] slotCenterInWindow(Minecraft client, int slot) {
		int left = (client.getWindow().getGuiScaledWidth() - IMAGE_WIDTH) / 2;
		int top = (client.getWindow().getGuiScaledHeight() - IMAGE_HEIGHT) / 2;
		int x = 8 + (slot % 9) * 18 + 8;
		int y = slot < 9 ? 142 + 8 : 84 + (slot / 9 - 1) * 18 + 8;
		double scale = client.getWindow().getGuiScale();
		return new double[] {(left + x) * scale, (top + y) * scale};
	}

	/**
	 * The line about one attribute in the tooltip the screen builds for the item in that slot, or "" if it has none.
	 * The line ends with the attribute's name, so "Armor" does not find the line for "Armor Toughness".
	 */
	static String tooltipLine(Minecraft client, int slot, String attributeKey) {
		ItemStack stack = client.player.getInventory().getItem(slot);
		String attribute = Component.translatable(attributeKey).getString();

		for (Component line : Screen.getTooltipFromItem(client, stack)) {
			String text = line.getString().strip();

			if (text.endsWith(attribute)) {
				return text;
			}
		}

		return "";
	}
}
