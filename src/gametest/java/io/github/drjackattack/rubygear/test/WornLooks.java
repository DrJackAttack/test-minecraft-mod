package io.github.drjackattack.rubygear.test;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;

import javax.imageio.ImageIO;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;

/**
 * How armor looks on a player: the player puts on a held piece, is looked at, and the colours in the picture are
 * counted. Ruby, emerald, and the game's missing-texture magenta are far enough apart in hue to tell from each other
 * and from the white wall behind the player.
 */
final class WornLooks {
	/** The pixels of a screenshot by colour. */
	record Colors(int ruby, int emerald, int missing) {
	}

	private WornLooks() {
	}

	/** A sunny day, with the survival player standing before a white wall on a white floor, looking away from it. */
	static void stage(ClientGameTestContext context, TestSingleplayerContext world) {
		world.getServer().runCommand("gamemode survival @a");
		world.getServer().runCommand("time set noon");
		world.getServer().runCommand("weather clear");
		world.getServer().runCommand("fill -3 -61 -8 8 -61 8 white_concrete");
		world.getServer().runCommand("fill -3 -60 -8 -3 -52 8 white_concrete");
		world.getServer().runCommand("tp @a 0.5 -60 0.5 -90 0");
		context.waitFor(client -> client.player.onGround() && client.player.getX() < 1.0);
		world.getConnection().waitForChunksRender();
	}

	/** The player holds the piece and right-clicks, and it goes from the hand onto the body. */
	static void putOn(ClientGameTestContext context, Item item) {
		Hands.hold(context, item);
		context.getInput().pressKey(options -> options.keyUse);
		context.waitFor(client -> client.player.getMainHandItem().isEmpty()
				&& (client.player.getItemBySlot(EquipmentSlot.HEAD).is(item)
						|| client.player.getItemBySlot(EquipmentSlot.CHEST).is(item)
						|| client.player.getItemBySlot(EquipmentSlot.LEGS).is(item)
						|| client.player.getItemBySlot(EquipmentSlot.FEET).is(item)));
	}

	/** Presses the change-view key twice, to look at the player from the front, and F1 to hide the HUD. */
	static void showFromFront(ClientGameTestContext context) {
		changeView(context);
		changeView(context);
		context.getInput().pressKey(options -> options.keyToggleGui);
		context.waitTick();
	}

	/**
	 * Back to the usual view with the HUD, after {@link #showFromFront}. Call it before the test ends: the game keeps
	 * the view for the next test.
	 */
	static void showNormal(ClientGameTestContext context) {
		changeView(context);
		context.getInput().pressKey(options -> options.keyToggleGui);
		context.waitTick();
	}

	private static void changeView(ClientGameTestContext context) {
		context.getInput().pressKey(options -> options.keyTogglePerspective);
		context.waitTick();
	}

	/** Takes a screenshot once the picture has settled, and counts its colours. */
	static Colors look(ClientGameTestContext context, String name) {
		context.waitTicks(20);
		return count(context.takeScreenshot(name));
	}

	static Colors count(Path screenshot) {
		BufferedImage image;

		try {
			image = ImageIO.read(screenshot.toFile());
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}

		int ruby = 0;
		int emerald = 0;
		int missing = 0;
		float[] hsb = new float[3];

		for (int x = 0; x < image.getWidth(); x++) {
			for (int y = 0; y < image.getHeight(); y++) {
				int rgb = image.getRGB(x, y);
				Color.RGBtoHSB((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF, hsb);
				float hue = hsb[0] * 360;

				// Greys, whites, and near-black have no hue worth naming.
				if (hsb[1] < 0.5F || hsb[2] < 0.15F) {
					continue;
				}

				if (hue >= 328 && hue <= 352) {
					ruby++;
				} else if (hue >= 120 && hue <= 165) {
					emerald++;
				} else if (hue >= 292 && hue <= 308 && hsb[2] >= 0.4F) {
					// Bright, so that the dark purple title of a "New recipes unlocked" message does not count.
					missing++;
				}
			}
		}

		return new Colors(ruby, emerald, missing);
	}
}
