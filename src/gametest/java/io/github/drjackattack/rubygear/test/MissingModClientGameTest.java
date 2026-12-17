package io.github.drjackattack.rubygear.test;

import java.util.List;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

/**
 * Given a server with Ruby Gear and a player whose game has Fabric API but not Ruby Gear, when the
 * player tries to join, then they do not enter the world, and the message they see says that Ruby Gear
 * is missing and to install it.
 */
// Cites TOR-01-AffKL3E, TOR-01-jhd532h
public class MissingModClientGameTest implements FabricClientGameTest {
	private static final int JOIN_TIMEOUT_TICKS = 1200;
	private static final int JOIN_ATTEMPTS = 3;
	private static final Component GENERIC_DISCONNECT = Component.translatable("multiplayer.disconnect.generic");

	@Override
	public void runTest(ClientGameTestContext context) {
		if (TestRun.current() != TestRun.MISSING_MOD) {
			return;
		}

		new InstalledMods(FabricLoader.getInstance().getGameDir()).holdOnlyFabricApi();
		StartupChecks.check(!FabricLoader.getInstance().isModLoaded("rubygear"), "This game has Ruby Gear");

		try (InstalledServer server = InstalledServer.start(context)) {
			server.mods().holdOnlyFabricApiAndRubyGear();

			String expected = "Ruby Gear is missing from your game. Install Ruby Gear "
					+ server.mods().rubyGearVersion() + " in your mods folder, next to Fabric API, then join again.";
			List<String> shown = List.of();

			// Minecraft's own client can lose the reason it was sent and show its generic "Disconnected": it closes
			// the connection before it stores the reason (Connection.disconnect). A player would join again, so the
			// test does too, for that text only. Any other text, or no message after the last try, fails.
			for (int attempt = 1; attempt <= JOIN_ATTEMPTS; attempt++) {
				server.startJoining(context);
				context.waitFor(client -> {
					StartupChecks.check(client.level == null, "The player entered the world");
					return client.gui.screen() instanceof DisconnectedScreen;
				}, JOIN_TIMEOUT_TICKS);
				shown = context.computeOnClient(client -> client.gui.screen().children().stream()
						.filter(AbstractWidget.class::isInstance)
						.map(widget -> ((AbstractWidget) widget).getMessage().getString())
						.toList());

				if (!shown.contains(GENERIC_DISCONNECT.getString()) || attempt == JOIN_ATTEMPTS) {
					break;
				}

				context.setScreen(TitleScreen::new);
			}

			context.takeScreenshot("missing-mod-message");
			StartupChecks.check(shown.contains(expected), "The player sees " + shown + " and not: " + expected);
			StartupChecks.check(!server.log().text().contains(" joined the game"), "The player entered the world");

			// TOR-01-jhd532h: the line the server writes about it is plain text with a level, too.
			StartupChecks.everyLineIsPlainTextWithLevel(server.log());
			StartupChecks.check(server.log().modLines().size() > 1, "The server logged nothing about the player");

			context.setScreen(TitleScreen::new);
		}

		TestRun.recordPassed(getClass());
	}
}
