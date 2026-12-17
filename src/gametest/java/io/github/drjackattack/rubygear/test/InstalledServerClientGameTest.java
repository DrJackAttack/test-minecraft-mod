package io.github.drjackattack.rubygear.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

/**
 * Given a dedicated server whose mods folder holds only Fabric API and Ruby Gear, when the operator
 * starts it, then it finishes starting and a player with the same files can join it.
 */
// Cites TOR-01-mSGTOkz, TOR-01-lET7fvV
public class InstalledServerClientGameTest implements FabricClientGameTest {
	private static final int JOIN_TIMEOUT_TICKS = 1200;

	@Override
	public void runTest(ClientGameTestContext context) {
		if (TestRun.current() != TestRun.INSTALLED) {
			return;
		}

		new InstalledMods(FabricLoader.getInstance().getGameDir()).holdOnlyFabricApiAndRubyGear();

		try (InstalledServer server = InstalledServer.start(context)) {
			server.mods().holdOnlyFabricApiAndRubyGear();

			// TOR-01-lET7fvV: the installed server lists the version of its own .jar.
			StartupChecks.check(server.log().listedModVersion().equals(server.mods().rubyGearVersion()),
					"The server lists a different version than its .jar");

			server.startJoining(context);
			context.waitFor(client -> {
				StartupChecks.check(!(client.gui.screen() instanceof DisconnectedScreen),
						"The server turned the player away. See its logs/latest.log");
				return client.level != null && client.player != null && client.gui.screen() == null;
			}, JOIN_TIMEOUT_TICKS);
			server.waitForLog(context, text -> text.contains(" joined the game"), 30, "report the player joining");
			context.takeScreenshot("joined-server");

			context.runOnClient(client -> {
				client.level.disconnect(Component.literal("Disconnecting"));
				client.disconnectWithSavingScreen();
			});
			context.waitFor(client -> client.level == null);
			context.setScreen(TitleScreen::new);
		}

		TestRun.recordPassed(getClass());
	}
}
