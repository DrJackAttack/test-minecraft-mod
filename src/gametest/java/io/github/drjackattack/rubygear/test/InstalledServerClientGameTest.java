package io.github.drjackattack.rubygear.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Given a dedicated server whose mods folder holds only Fabric API and Ruby Gear, when the operator
 * starts it, then it finishes starting and a player with the same files can join it.
 */
// Cites TOR-01-mSGTOkz, TOR-01-lET7fvV
public class InstalledServerClientGameTest implements FabricClientGameTest {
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

			server.join(context);
			context.takeScreenshot("joined-server");
			server.leave(context);
		}

		TestRun.recordPassed(getClass());
	}
}
