package io.github.drjackattack.rubygear.test;

import java.util.function.Predicate;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

/** What a player does with the mouse and keyboard: picks a hotbar slot, looks, opens blocks, and clicks in screens. */
final class Hands {
	private static final int IMAGE_WIDTH = 176;

	private Hands() {
	}

	/** Presses the number key of the hotbar slot that holds the item, and waits until it is in the hand. */
	static void hold(ClientGameTestContext context, Item item) {
		context.waitFor(client -> hotbarSlot(client, item) >= 0);
		int slot = context.computeOnClient(client -> hotbarSlot(client, item));
		context.getInput().pressKey(options -> options.keyHotbarSlots[slot]);
		context.waitFor(client -> client.player.getMainHandItem().is(item));
	}

	private static int hotbarSlot(Minecraft client, Item item) {
		for (int slot = 0; slot < 9; slot++) {
			if (client.player.getInventory().getItem(slot).is(item)) {
				return slot;
			}
		}

		return -1;
	}

	/** Points the crosshair at a block and waits until the game agrees that it is there. */
	static void lookAt(ClientGameTestContext context, BlockPos pos) {
		context.getInput().lookAt(pos);
		context.waitFor(client -> client.hitResult instanceof BlockHitResult hit && hit.getBlockPos().equals(pos));
	}

	/** Waits until the crosshair is on a creature within reach and the next hit would be at full strength. */
	static void awaitFullStrength(ClientGameTestContext context) {
		// The server counts the recharge by itself. A second more than it needs covers a server that lags behind.
		context.waitTicks(40);
		context.waitFor(client -> client.hitResult instanceof EntityHitResult
				&& client.player.getAttackStrengthScale(0.0F) >= 1.0F && client.player.onGround());
	}

	/** Right-clicks a block and waits for the screen it opens. */
	static void open(ClientGameTestContext context, BlockPos pos, Class<? extends Screen> screen) {
		lookAt(context, pos);
		context.getInput().pressKey(options -> options.keyUse);
		context.waitForScreen(screen);
	}

	/** Closes the open screen with the inventory key. */
	static void closeScreen(ClientGameTestContext context) {
		context.getInput().pressKey(options -> options.keyInventory);
		context.waitForScreen(null);
	}

	/** The first slot of the open screen, from that index on, that holds the item. Waits for the server to fill it. */
	static int slotWith(ClientGameTestContext context, int from, Item item) {
		Predicate<Minecraft> found = client -> findSlot(client, from, item) >= 0;
		context.waitFor(found);
		return context.computeOnClient(client -> findSlot(client, from, item));
	}

	private static int findSlot(Minecraft client, int from, Item item) {
		AbstractContainerMenu menu = client.player.containerMenu;

		for (int index = from; index < menu.slots.size(); index++) {
			if (menu.getSlot(index).getItem().is(item)) {
				return index;
			}
		}

		return -1;
	}

	static void clickSlot(ClientGameTestContext context, int slot) {
		clickSlot(context, slot, InputConstants.MOUSE_BUTTON_LEFT);
	}

	/** With a stack on the cursor, this puts one item of it in the slot. */
	static void rightClickSlot(ClientGameTestContext context, int slot) {
		clickSlot(context, slot, InputConstants.MOUSE_BUTTON_RIGHT);
	}

	/** Picks up the slot's whole stack and puts it down in another slot. */
	static void moveStack(ClientGameTestContext context, int from, int to) {
		clickSlot(context, from);
		context.waitFor(client -> !client.player.containerMenu.getCarried().isEmpty());
		clickSlot(context, to);
		context.waitFor(client -> client.player.containerMenu.getCarried().isEmpty());
	}

	/** Moves the slot's whole stack to the first empty hotbar slot. Every screen used here shows the hotbar last. */
	static void moveToHotbar(ClientGameTestContext context, int from) {
		moveStack(context, from, context.computeOnClient(client -> {
			AbstractContainerMenu menu = client.player.containerMenu;

			for (int index = menu.slots.size() - 9; index < menu.slots.size(); index++) {
				if (!menu.getSlot(index).hasItem()) {
					return index;
				}
			}

			throw new AssertionError("The hotbar is full");
		}));
	}

	private static void clickSlot(ClientGameTestContext context, int slot, int button) {
		pointAtSlot(context, slot);
		context.getInput().pressMouse(button);
	}

	private static void pointAtSlot(ClientGameTestContext context, int index) {
		int[] center = context.computeOnClient(client -> {
			Slot slot = client.player.containerMenu.getSlot(index);
			return new int[] {slot.x + 8, slot.y + 8};
		});
		pointAt(context, center[0], center[1]);
	}

	/** Moves the cursor to a place in the open container screen, counted in GUI pixels from its top left corner. */
	static void pointAt(ClientGameTestContext context, int x, int y) {
		double[] cursor = context.computeOnClient(client -> {
			// The game's own sizes: a chest is as high as its rows, the other screens used here are 166 high.
			int height = client.player.containerMenu instanceof ChestMenu chest ? 114 + chest.getRowCount() * 18 : 166;
			int left = (client.getWindow().getGuiScaledWidth() - IMAGE_WIDTH) / 2;
			int top = (client.getWindow().getGuiScaledHeight() - height) / 2;
			double scale = client.getWindow().getGuiScale();
			return new double[] {(left + x) * scale, (top + y) * scale};
		});
		context.getInput().setCursorPos(cursor[0], cursor[1]);
		context.waitTick();
	}

	/** An item's name, count, wear, and enchantments as one line, to compare before and after. */
	static String describe(ItemStack stack) {
		StringBuilder text = new StringBuilder();
		text.append(BuiltInRegistries.ITEM.getKey(stack.getItem())).append(" x").append(stack.getCount());
		text.append(", wear ").append(stack.getDamageValue()).append(", enchantments ");
		text.append(stack.getOrDefault(DataComponents.ENCHANTMENTS,
				ItemEnchantments.EMPTY).entrySet().stream()
				.map(entry -> entry.getKey().getRegisteredName() + " " + entry.getIntValue())
				.sorted().toList());
		return text.toString();
	}
}
