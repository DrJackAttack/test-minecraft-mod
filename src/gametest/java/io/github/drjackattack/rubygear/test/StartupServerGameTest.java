package io.github.drjackattack.rubygear.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.gametest.framework.GameTestHelper;

/** Given a server with Ruby Gear, when it is started, then its log shows the mod. */
public class StartupServerGameTest {
	private final GameLog log = new GameLog(FabricLoader.getInstance().getGameDir());

	// Cites TOR-01-lET7fvV
	@GameTest
	public void serverListsModWithVersion(GameTestHelper helper) {
		StartupChecks.listsModWithVersion(log);
		helper.succeed();
	}

	// Cites TOR-01-8lrPLaS
	@GameTest
	public void firstLineOnServerNamesModAndVersion(GameTestHelper helper) {
		StartupChecks.firstLineNamesModAndVersion(log);
		helper.succeed();
	}

	// Cites TOR-01-jhd532h
	@GameTest
	public void everyLineOnServerIsPlainTextWithLevel(GameTestHelper helper) {
		StartupChecks.everyLineIsPlainTextWithLevel(log);
		helper.succeed();
	}
}
