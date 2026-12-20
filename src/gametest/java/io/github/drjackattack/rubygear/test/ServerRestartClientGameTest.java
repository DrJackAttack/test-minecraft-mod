package io.github.drjackattack.rubygear.test;

import java.util.Map;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.core.BlockPos;

import io.github.drjackattack.rubygear.registry.RubyBlocks;
import io.github.drjackattack.rubygear.registry.RubyItems;

/**
 * Given a player on a server has an enchanted, worn Ruby Sword, rubies in a chest, and a placed block of Ruby Ore, when
 * the player leaves, the server is restarted, and the player joins again, then all three are as they were.
 */
// Cites TOR-04-Uo10Qf9
public class ServerRestartClientGameTest implements FabricClientGameTest {
	private static final BlockPos CHEST = new BlockPos(2, -60, 0);
	private static final BlockPos ORE = new BlockPos(1, -60, 2);
	private static final int CHEST_SLOTS = 27;
	private static final int RUBIES = 37;

	@Override
	public void runTest(ClientGameTestContext context) {
		if (TestRun.current() != TestRun.INSTALLED) {
			return;
		}

		String swordBefore;

		try (InstalledServer server = InstalledServer.start(context)) {
			server.run(context, "gamerule spawn_mobs false");
			server.join(context);
			server.run(context, "tp @a 0.5 -60 0.5 -90 0", "Teleported");
			server.run(context, "setblock 2 -60 0 chest[facing=west]", "Changed the block");
			server.run(context, "item replace entity @a hotbar.0 with rubygear:ruby_sword"
					+ "[enchantments={\"minecraft:sharpness\":3,\"minecraft:unbreaking\":2},damage=123]");
			server.run(context, "item replace entity @a hotbar.1 with rubygear:ruby " + RUBIES);
			server.run(context, "item replace entity @a hotbar.2 with rubygear:ruby_ore");
			context.waitFor(client -> client.player.getInventory().countItem(RubyItems.RUBY_SWORD) == 1);

			// The player puts the rubies in the chest and places the ore.
			Hands.open(context, CHEST, ContainerScreen.class);
			Hands.moveStack(context, Hands.slotWith(context, CHEST_SLOTS, RubyItems.RUBY), 4);
			Hands.closeScreen(context);
			Hands.hold(context, RubyItems.RUBY_ORE);
			Hands.lookAt(context, ORE.below());
			context.getInput().pressKey(options -> options.keyUse);
			server.run(context, "execute if block 1 -60 2 rubygear:ruby_ore", "Test passed");

			Hands.hold(context, RubyItems.RUBY_SWORD);
			swordBefore = context.computeOnClient(client -> Hands.describe(client.player.getMainHandItem()));
			StartupChecks.check(swordBefore.contains("wear 123") && swordBefore.contains("minecraft:sharpness 3")
					&& swordBefore.contains("minecraft:unbreaking 2"), "Not the sword to test with: " + swordBefore);
			context.takeScreenshot("before-restart");
			server.leave(context);
			server.stop(context);
		}

		try (InstalledServer server = InstalledServer.startAgain(context, Map.of())) {
			server.join(context);
			Hands.hold(context, RubyItems.RUBY_SWORD);
			String swordAfter = context.computeOnClient(client -> Hands.describe(client.player.getMainHandItem()));
			StartupChecks.check(swordAfter.equals(swordBefore),
					"The sword was \"" + swordBefore + "\" and is now \"" + swordAfter + "\"");

			context.waitFor(client -> client.level.getBlockState(ORE).is(RubyBlocks.RUBY_ORE));
			context.takeScreenshot("after-restart");

			Hands.open(context, CHEST, ContainerScreen.class);
			Hands.slotWith(context, 0, RubyItems.RUBY);
			int rubies = context.computeOnClient(client -> {
				int found = 0;

				for (int slot = 0; slot < CHEST_SLOTS; slot++) {
					if (client.player.containerMenu.getSlot(slot).getItem().is(RubyItems.RUBY)) {
						found += client.player.containerMenu.getSlot(slot).getItem().getCount();
					}
				}

				return found;
			});
			context.takeScreenshot("chest-after-restart");
			StartupChecks.check(rubies == RUBIES, "The chest held " + RUBIES + " rubies and now holds " + rubies);
			Hands.closeScreen(context);
			server.leave(context);
		}

		TestRun.recordPassed(getClass());
	}
}
