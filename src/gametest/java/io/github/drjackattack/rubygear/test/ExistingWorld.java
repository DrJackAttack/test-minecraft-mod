package io.github.drjackattack.rubygear.test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

/**
 * What {@link ExistingWorldMaker}, which makes the world without Ruby Gear, and {@link ExistingWorldClientGameTest},
 * which adds the mod to it, must do in the same way: the server's settings, the player's tour, and how the items that
 * the player sees are written down.
 */
final class ExistingWorld {
	/** The world belongs to this player, who is known by name because the test server has no accounts. */
	static final String PLAYER = "Explorer";
	/** The short view distance keeps the saved world small. */
	static final Map<String, String> SERVER = Map.of("level-type", "minecraft\\:normal", "level-seed", "ruby friends",
			"view-distance", "2", "simulation-distance", "2", "difficulty", "normal");
	/** Runs a command from the house. A marker, an invisible entity that the game saves, remembers where that is. */
	static final String AT_HOME = "execute at @e[type=marker,tag=home] run ";
	/** The chest stands this far east of the place in the house where the player leaves the game. */
	private static final int CHEST_DISTANCE = 2;
	private static final int CHEST_SLOTS = 27;
	/** How far east and south of the house the player explores, in blocks. */
	private static final int[][] TOUR = {{0, 0}, {48, 0}, {48, 48}, {0, 48}, {0, 0}};

	private ExistingWorld() {
	}

	static void isPlayedByItsPlayer(ClientGameTestContext context) {
		String name = context.computeOnClient(client -> client.getUser().getName());
		StartupChecks.check(name.equals(PLAYER), "This game's player is " + name + ", not " + PLAYER);
	}

	/** Copies a world to this game's folder, where {@link SavedWorld} may read it. */
	static SavedWorld copyToRead(Path world, String name) {
		Path copy = FabricLoader.getInstance().getGameDir().resolve("compared-worlds").resolve(name);
		TestFiles.delete(copy);
		TestFiles.copy(world, copy);
		return new SavedWorld(copy);
	}

	/** Flies over the explored area, so that the server loads all of it, and ends in the house. */
	static void tour(ClientGameTestContext context, InstalledServer server) {
		server.run(context, "gamemode spectator " + PLAYER);

		for (int[] stop : TOUR) {
			server.run(context, AT_HOME + "tp " + PLAYER + " ~" + stop[0] + " 140 ~" + stop[1], "Teleported");
			// Time for the chunks in view to load, and for water and lava in them to come to rest.
			context.waitTicks(200);
		}

		server.run(context, AT_HOME + "tp " + PLAYER + " ~ ~ ~ -90 0", "Teleported");
		server.run(context, "gamemode survival " + PLAYER);
		context.waitTicks(20);
	}

	/** Writes down every item the player carries and, after opening it, every item in the chest. */
	static List<String> items(ClientGameTestContext context) {
		BlockPos chest = context.computeOnClient(client -> client.player.blockPosition().east(CHEST_DISTANCE));
		context.waitFor(client -> client.level.getBlockState(chest).is(Blocks.CHEST));
		List<String> items = new ArrayList<>(context.computeOnClient(client -> {
			Inventory inventory = client.player.getInventory();
			List<String> carried = new ArrayList<>();

			for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
				add(carried, "player", slot, inventory.getItem(slot), client.level.registryAccess());
			}

			return carried;
		}));
		Hands.open(context, chest, ContainerScreen.class);
		// The server sends what is in the chest right after it opens.
		context.waitTicks(20);
		context.takeScreenshot("chest");
		items.addAll(context.computeOnClient(client -> {
			List<String> stored = new ArrayList<>();

			for (int slot = 0; slot < CHEST_SLOTS; slot++) {
				add(stored, "chest", slot, client.player.containerMenu.getSlot(slot).getItem(),
						client.level.registryAccess());
			}

			return stored;
		}));
		Hands.closeScreen(context);
		return items;
	}

	/** Everything the game saves about the item: its name, count, wear, enchantments, and so on. */
	private static void add(List<String> items, String where, int slot, ItemStack stack,
			HolderLookup.Provider registries) {
		if (!stack.isEmpty()) {
			items.add(where + " slot " + slot + ": " + ItemStack.CODEC
					.encodeStart(RegistryOps.create(NbtOps.INSTANCE, registries), stack).getOrThrow());
		}
	}

	/** Every block that differs between two saves of the world, in chunks that were complete in the first. */
	static List<String> changedBlocks(Map<Long, SavedWorld.Chunk> before, Map<Long, SavedWorld.Chunk> after) {
		List<String> changed = new ArrayList<>();

		for (Map.Entry<Long, SavedWorld.Chunk> chunk : before.entrySet()) {
			SavedWorld.Chunk now = after.get(chunk.getKey());

			if (now == null) {
				changed.add(chunk.getValue().pos() + " is gone");
			} else {
				changed.addAll(chunk.getValue().differences(now));
			}
		}

		return changed;
	}

	static String some(List<String> lines) {
		return lines.size() + " in all, the first: " + lines.stream().limit(10).toList();
	}
}
