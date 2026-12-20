package io.github.drjackattack.rubygear.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.EquipmentSlot;

/**
 * One of the two players who wear the full ruby suit while {@link ThreePlayersSuitLightClientGameTest} looks on, in a
 * game of their own that it starts. One of the two takes the helmet off by hand when asked.
 */
// Cites TOR-06-pI2j2hg
public class SuitFriendClientGameTest implements FabricClientGameTest {
	/** Long enough for the other game to start. */
	private static final int TIMEOUT_SECONDS = 600;

	@Override
	public void runTest(ClientGameTestContext context) {
		if (TestRun.current() != TestRun.SUIT_FRIEND) {
			return;
		}

		new InstalledMods(FabricLoader.getInstance().getGameDir()).holdOnlyFabricApiAndRubyGear();
		Signals signals = SecondGame.signalsFromSecondGame();

		try {
			String name = InstalledServer.join(context, SecondGame.serverAddress());
			signals.send("joined");

			if (name.equals(ThreePlayersSuitLightClientGameTest.TAKES_OFF)) {
				signals.await(context, "take-off", TIMEOUT_SECONDS, () -> { });
				takeHelmetOff(context);
				signals.send("taken-off");
			}

			signals.await(context, "done", TIMEOUT_SECONDS, () -> { });
			InstalledServer.disconnect(context);
			TestRun.recordPassed(getClass());
		} catch (RuntimeException | Error e) {
			signals.sendFailure(e);
			throw e;
		}
	}

	private static void takeHelmetOff(ClientGameTestContext context) {
		context.getInput().pressKey(options -> options.keyInventory);
		context.waitForScreen(InventoryScreen.class);
		// Slot 5 of the inventory screen holds the helmet, and slot 9 is the first one below the armor.
		Hands.moveStack(context, 5, 9);
		Hands.closeScreen(context);
		context.waitFor(client -> client.player.getItemBySlot(EquipmentSlot.HEAD).isEmpty());
	}
}
