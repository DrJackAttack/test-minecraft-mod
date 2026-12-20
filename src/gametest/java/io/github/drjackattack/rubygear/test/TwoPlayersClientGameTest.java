package io.github.drjackattack.rubygear.test;

import java.nio.file.Path;
import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import io.github.drjackattack.rubygear.registry.RubyItems;

/**
 * Two players with Ruby Gear on an installed server, each in a game of their own. This is the first player, who mines,
 * crafts, gives, swings, and puts on armor. {@link FriendClientGameTest} is the second, who checks what they see and
 * get.
 */
// Cites TOR-04-Gs69jYs, TOR-04-FlFoXgz, TOR-04-P71Nw1n, TOR-05-F31gzCt
public class TwoPlayersClientGameTest implements FabricClientGameTest {
	static final String FIRST_PLAYER = "Miner";
	static final String FRIEND = "Friend";
	/** The grass of a flat world is at height -61, so the players stand at -60, facing each other along x. */
	static final BlockPos ORE = new BlockPos(2, -60, 2);
	private static final BlockPos CRAFTING_TABLE = new BlockPos(0, -60, -2);
	private static final BlockPos ENCHANTING_TABLE = new BlockPos(2, -60, -2);
	private static final int MOST_HITS = 60;

	@Override
	public void runTest(ClientGameTestContext context) {
		if (TestRun.current() != TestRun.TWO_PLAYERS) {
			return;
		}

		new InstalledMods(FabricLoader.getInstance().getGameDir()).holdOnlyFabricApiAndRubyGear();

		try (InstalledServer server = InstalledServer.start(context)) {
			server.mods().holdOnlyFabricApiAndRubyGear();
			server.run(context, "gamerule spawn_mobs false");
			server.run(context, "gamerule advance_time false");
			server.run(context, "time set day");

			try (SecondGame friend = SecondGame.start(context, TestRun.FRIEND,
					Path.of(System.getProperty("rubygear.test.friendDir")), FRIEND, server.address())) {
				server.join(context);
				friend.await(context, "joined");
				server.run(context, "list", "2 of a max of");
				server.run(context, "tp " + FIRST_PLAYER + " 0.5 -60 0.5 -90 0", "Teleported");
				server.run(context, "tp " + FRIEND + " 5.5 -60 0.5 90 0", "Teleported");

				friendSeesOreMined(context, server, friend);
				friendGetsTheSameSword(context, server, friend);
				friendSeesGearSwung(context, server, friend);
				friendSeesArmorWorn(context, server, friend);
				friend.awaitPassed(context, FriendClientGameTest.class);
			}

			server.leave(context);
		}

		TestRun.recordPassed(getClass());
	}

	/** TOR-04-Gs69jYs: one player mines ruby ore with a diamond pickaxe while the other looks on. */
	private static void friendSeesOreMined(ClientGameTestContext context, InstalledServer server, SecondGame friend) {
		server.run(context, "setblock " + coordinates(ORE) + " rubygear:ruby_ore", "Changed the block");
		server.run(context, "item replace entity " + FIRST_PLAYER + " hotbar.0 with diamond_pickaxe");
		Hands.hold(context, Items.DIAMOND_PICKAXE);
		friend.send("ore-placed", "");
		friend.await(context, "sees-ore");

		Hands.lookAt(context, ORE);
		context.getInput().holdKey(options -> options.keyAttack);
		context.waitFor(client -> client.level.getBlockState(ORE).isAir());
		context.getInput().releaseKey(options -> options.keyAttack);
		friend.await(context, "saw-ore-mined");
	}

	/** TOR-04-FlFoXgz: one player crafts, enchants, and wears a Ruby Sword, then drops it for the other. */
	private static void friendGetsTheSameSword(ClientGameTestContext context, InstalledServer server,
			SecondGame friend) {
		server.run(context, "clear " + FIRST_PLAYER);
		server.run(context, "setblock " + coordinates(CRAFTING_TABLE) + " crafting_table", "Changed the block");
		server.run(context, "setblock " + coordinates(ENCHANTING_TABLE) + " enchanting_table", "Changed the block");
		server.run(context, "give " + FIRST_PLAYER + " rubygear:ruby 2", "Gave 2");
		server.run(context, "give " + FIRST_PLAYER + " stick", "Gave 1");
		server.run(context, "give " + FIRST_PLAYER + " lapis_lazuli 3", "Gave 3");
		server.run(context, "xp set " + FIRST_PLAYER + " 30 levels");
		craftSword(context);
		enchantSword(context);
		wearSword(context, server);

		context.getInput().lookAt(-90.0F, 0.0F);
		String before = context.computeOnClient(client -> Hands.describe(client.player.getMainHandItem()));
		context.takeScreenshot("worn-enchanted-sword");
		context.getInput().pressKey(options -> options.keyDrop);
		context.waitFor(client -> client.player.getMainHandItem().isEmpty());
		friend.send("sword-dropped", "");
		String after = friend.await(context, "picked-up-sword");
		StartupChecks.check(after.equals(before), "The sword was \"" + before + "\" and became \"" + after + "\"");
		context.runOnClient(client -> StartupChecks.check(
				client.player.getInventory().countItem(RubyItems.RUBY_SWORD) == 0, "Both players have the sword"));
	}

	private static void craftSword(ClientGameTestContext context) {
		Hands.open(context, CRAFTING_TABLE, CraftingScreen.class);
		// Slot 0 is the result and slots 1 to 9 are the grid, in rows.
		int rubies = Hands.slotWith(context, 10, RubyItems.RUBY);
		Hands.clickSlot(context, rubies);
		Hands.rightClickSlot(context, 2);
		Hands.rightClickSlot(context, 5);
		Hands.moveStack(context, Hands.slotWith(context, 10, Items.STICK), 8);
		int result = Hands.slotWith(context, 0, RubyItems.RUBY_SWORD);
		StartupChecks.check(result == 0, "The Ruby Sword is not in the result slot");
		Hands.moveToHotbar(context, result);
		Hands.closeScreen(context);
	}

	private static void enchantSword(ClientGameTestContext context) {
		Hands.open(context, ENCHANTING_TABLE, EnchantmentScreen.class);
		Hands.moveStack(context, Hands.slotWith(context, 2, RubyItems.RUBY_SWORD), 0);
		Hands.moveStack(context, Hands.slotWith(context, 2, Items.LAPIS_LAZULI), 1);
		context.waitFor(client -> ((EnchantmentMenu) client.player.containerMenu).costs[0] > 0);
		context.waitTicks(2);
		// The first of the three offers, which are 108 by 19 and start at (60, 14).
		Hands.pointAt(context, 60 + 54, 14 + 9);
		context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.waitFor(client -> client.player.containerMenu.getSlot(0).getItem().isEnchanted());
		context.takeScreenshot("enchanted-sword");
		Hands.moveToHotbar(context, 0);
		Hands.closeScreen(context);
	}

	/** Hits a creature until the sword shows wear. Unbreaking, if the table gave that, can spare it a few times. */
	private static void wearSword(ClientGameTestContext context, InstalledServer server) {
		server.run(context, "summon iron_golem 0.5 -60 3.0 {NoAI:1b,Tags:[\"target\"],Health:1000f,"
				+ "attributes:[{id:\"minecraft:max_health\",base:1000}]}", "Summoned");
		Hands.hold(context, RubyItems.RUBY_SWORD);
		context.getInput().lookAt(0.0F, 10.0F);

		for (int hit = 0; hit < MOST_HITS && context.computeOnClient(
				client -> client.player.getMainHandItem().getDamageValue() == 0); hit++) {
			Hands.awaitFullStrength(context);
			context.getInput().pressKey(options -> options.keyAttack);
			context.waitTicks(10);
		}

		context.runOnClient(client -> {
			StartupChecks.check(client.player.getMainHandItem().getDamageValue() > 0, "The sword shows no wear");
			StartupChecks.check(client.player.getMainHandItem().isEnchanted(), "The sword is not enchanted");
		});
		server.run(context, "kill @e[tag=target]", "Killed");
	}

	/** TOR-04-P71Nw1n: one player holds and swings each piece of ruby gear while the other looks at them. */
	private static void friendSeesGearSwung(ClientGameTestContext context, InstalledServer server, SecondGame friend) {
		server.run(context, "clear " + FIRST_PLAYER);
		server.run(context, "clear " + FRIEND);
		server.run(context, "tp " + FIRST_PLAYER + " 0.5 -60 0.5 -90 0", "Teleported");
		server.run(context, "tp " + FRIEND + " 4.0 -60 0.5 90 0", "Teleported");

		List<Item> gear = rubyGear();

		for (Item item : gear) {
			String name = BuiltInRegistries.ITEM.getKey(item).getPath();
			server.run(context, "item replace entity " + FIRST_PLAYER + " hotbar." + gear.indexOf(item)
					+ " with rubygear:" + name);
		}

		for (Item item : gear) {
			String name = BuiltInRegistries.ITEM.getKey(item).getPath();
			Hands.hold(context, item);
			friend.send("swinging-" + name, "");
			friend.await(context, "saw-" + name,
					() -> context.getInput().pressKey(options -> options.keyAttack));
		}
	}

	/** TOR-05-F31gzCt: one player puts on each piece of ruby armor in turn while the other looks at them. */
	private static void friendSeesArmorWorn(ClientGameTestContext context, InstalledServer server, SecondGame friend) {
		server.run(context, "clear " + FIRST_PLAYER);
		context.waitFor(client -> client.player.getInventory().isEmpty());
		// Nothing else red in the friend's view: the Ruby that still lies on the ground turns, and so changes size.
		server.run(context, "kill @e[type=item]");
		server.run(context, "setblock " + coordinates(CRAFTING_TABLE) + " air", "Changed the block");
		server.run(context, "setblock " + coordinates(ENCHANTING_TABLE) + " air", "Changed the block");
		friend.send("armor-ready", "");
		friend.await(context, "saw-no-armor");

		for (Item item : rubyArmor()) {
			String name = BuiltInRegistries.ITEM.getKey(item).getPath();
			server.run(context, "clear " + FIRST_PLAYER);
			server.run(context, "item replace entity " + FIRST_PLAYER + " hotbar.0 with rubygear:" + name);
			WornLooks.putOn(context, item);
			friend.send("wearing-" + name, "");
			friend.await(context, "saw-" + name);
		}
	}

	/** A method, not a constant, as for {@link #rubyGear}. */
	static List<Item> rubyArmor() {
		return List.of(RubyItems.RUBY_HELMET, RubyItems.RUBY_CHESTPLATE, RubyItems.RUBY_LEGGINGS,
				RubyItems.RUBY_BOOTS);
	}

	/** A method, not a constant: the game loads this class in runs without Ruby Gear, too. */
	static List<Item> rubyGear() {
		return List.of(RubyItems.RUBY_SWORD, RubyItems.RUBY_PICKAXE, RubyItems.RUBY_AXE, RubyItems.RUBY_SHOVEL,
				RubyItems.RUBY_HOE);
	}

	private static String coordinates(BlockPos pos) {
		return pos.getX() + " " + pos.getY() + " " + pos.getZ();
	}
}
