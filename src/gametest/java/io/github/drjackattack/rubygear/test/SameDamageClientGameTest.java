package io.github.drjackattack.rubygear.test;

import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.github.drjackattack.rubygear.registry.RubyItems;

/**
 * Given a player has an unenchanted Ruby Sword in a single-player world and on a server set to the same difficulty,
 * when the player hits an iron golem at full strength in each, then the damage is the same in both.
 */
// Cites TOR-04-iXygDk5
public class SameDamageClientGameTest implements FabricClientGameTest {
	private static final Logger LOGGER = LoggerFactory.getLogger("rubygear-test");
	private static final Pattern HEALTH = Pattern.compile("has the following entity data: ([0-9.]+)f");
	private static final int ANSWER_TIMEOUT_TICKS = 100;

	@Override
	public void runTest(ClientGameTestContext context) {
		if (TestRun.current() != TestRun.INSTALLED) {
			return;
		}

		double alone;

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();
			alone = damageOfOneHit(context, command -> runAlone(context, world, command));
		}

		double onServer;

		try (InstalledServer server = InstalledServer.start(context)) {
			server.run(context, "gamerule spawn_mobs false");
			server.join(context);
			onServer = damageOfOneHit(context, command -> server.run(context, command));
			server.leave(context);
		}

		LOGGER.info("One hit does {} damage in single-player and {} on a server", alone, onServer);
		StartupChecks.check(alone > 0, "The hit did no damage in single-player");
		StartupChecks.check(alone == onServer,
				"One hit does " + alone + " damage in single-player and " + onServer + " on a server");
		TestRun.recordPassed(getClass());
	}

	/** The same steps in both worlds. The creature's health comes from the game's own data command. */
	private static double damageOfOneHit(ClientGameTestContext context, Function<String, String> console) {
		console.apply("difficulty normal");
		String difficulty = console.apply("difficulty");
		StartupChecks.check(difficulty.contains("The difficulty is Normal"), "Not normal difficulty: " + difficulty);
		console.apply("gamemode survival @a");
		console.apply("clear @a");
		console.apply("item replace entity @a hotbar.0 with rubygear:ruby_sword");
		console.apply("tp @a 0.5 -60 0.5 -90 10");
		console.apply("summon iron_golem 3.0 -60 0.5 {NoAI:1b,Tags:[\"target\"]}");
		Hands.hold(context, RubyItems.RUBY_SWORD);
		context.runOnClient(client -> StartupChecks.check(!client.player.getMainHandItem().isEnchanted(),
				"The sword is enchanted"));
		double before = health(console);
		Hands.awaitFullStrength(context);
		context.getInput().pressKey(options -> options.keyAttack);
		context.waitTicks(20);
		return before - health(console);
	}

	private static double health(Function<String, String> console) {
		String answer = console.apply("data get entity @e[tag=target,limit=1] Health");
		Matcher matcher = HEALTH.matcher(answer);
		StartupChecks.check(matcher.find(), "The game did not give the creature's health: " + answer);
		return Double.parseDouble(matcher.group(1));
	}

	/** Runs a command in the single-player world and returns what the game writes to its log about it. */
	private static String runAlone(ClientGameTestContext context, TestSingleplayerContext world, String command) {
		GameLog log = new GameLog(FabricLoader.getInstance().getGameDir());
		int before = log.text().length();
		world.getServer().runCommand(command);

		for (int tick = 0; tick < ANSWER_TIMEOUT_TICKS && log.text().length() == before; tick++) {
			context.waitTick();
		}

		return log.text().substring(before);
	}
}
