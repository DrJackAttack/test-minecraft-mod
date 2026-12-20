package io.github.drjackattack.rubygear.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.TitleScreen;

/**
 * Given a game with Ruby Gear, when the player starts it, then it reaches the title screen, lets the
 * player enter a new world, and shows the mod in its log.
 */
// Cites TOR-01-6y7q2lC, TOR-01-lET7fvV, TOR-01-8lrPLaS, TOR-01-jhd532h
public class StartupClientGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		if (TestRun.current() != TestRun.DEVELOPMENT && TestRun.current() != TestRun.INSTALLED) {
			return;
		}

		GameLog log = new GameLog(FabricLoader.getInstance().getGameDir());

		// TOR-01-6y7q2lC: the title screen, then a new world.
		context.waitForScreen(TitleScreen.class);
		context.takeScreenshot("title-screen");

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();
			context.runOnClient(client -> StartupChecks.check(client.player != null, "The player is not in the world"));
			context.takeScreenshot("new-world");
		}

		// TOR-01-lET7fvV
		StartupChecks.listsModWithVersion(log);

		if (TestRun.current() == TestRun.INSTALLED) {
			InstalledMods mods = new InstalledMods(FabricLoader.getInstance().getGameDir());
			mods.holdOnlyFabricApiAndRubyGear();
			StartupChecks.check(log.listedModVersion().equals(mods.rubyGearVersion()),
					"The log lists " + log.listedModVersion() + " but the .jar is " + mods.rubyGearVersion());
		}

		// TOR-01-8lrPLaS
		StartupChecks.firstLineNamesModAndVersion(log);
		// TOR-01-jhd532h
		StartupChecks.everyLineIsPlainTextWithLevel(log);

		TestRun.recordPassed(getClass());
	}
}
