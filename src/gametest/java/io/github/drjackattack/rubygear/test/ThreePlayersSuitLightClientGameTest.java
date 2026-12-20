package io.github.drjackattack.rubygear.test;

import java.nio.file.Path;
import java.util.function.Consumer;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;

/**
 * Three players with Ruby Gear on an installed server, each in a game of their own, in a dark cave. This is the one
 * without a suit, who checks what they see. The other two play {@link SuitFriendClientGameTest}.
 */
// Cites TOR-06-pI2j2hg
public class ThreePlayersSuitLightClientGameTest implements FabricClientGameTest {
	static final String FIRST_PLAYER = "Miner";
	/** The wearer who takes a piece off. */
	static final String TAKES_OFF = "Wearer";
	/** The wearer who keeps the suit on. */
	static final String KEEPS_ON = "Keeper";
	/** A flat world's grass is at height -61. */
	private static final int FLOOR = -60;
	private static final BlockPos CAVE_FROM = new BlockPos(-14, FLOOR, -9);
	private static final BlockPos CAVE_TO = new BlockPos(14, FLOOR + 4, 9);
	private static final BlockPos TAKES_OFF_AT = new BlockPos(-5, FLOOR, 2);
	private static final BlockPos KEEPS_ON_AT = new BlockPos(5, FLOOR, 2);
	private static final int ONE_SECOND = 20;

	@Override
	public void runTest(ClientGameTestContext context) {
		if (TestRun.current() != TestRun.THREE_PLAYERS) {
			return;
		}

		new InstalledMods(FabricLoader.getInstance().getGameDir()).holdOnlyFabricApiAndRubyGear();

		try (InstalledServer server = InstalledServer.start(context)) {
			server.mods().holdOnlyFabricApiAndRubyGear();
			Consumer<String> command = text -> server.run(context, text);
			command.accept("gamerule spawn_mobs false");
			command.accept("gamerule advance_time false");
			command.accept("forceload add -16 -16 15 15");
			DarkCave.build(command, CAVE_FROM, CAVE_TO);
			DarkCave.fill(command, new BlockPos(0, FLOOR, 0), new BlockPos(0, FLOOR + 4, 1), "stone");

			// One after the other: two games starting at once ask much of the computer.
			try (SecondGame takesOff = start(context, "rubygear.test.wearerDir", TAKES_OFF, server);
					SecondGame keepsOn = start(context, "rubygear.test.keeperDir", KEEPS_ON, server)) {
				server.join(context);
				takesOff.await(context, "joined");
				keepsOn.await(context, "joined");
				seeOnlyTheOtherLight(context, command, takesOff);
				takesOff.send("done", "");
				keepsOn.send("done", "");
				takesOff.awaitPassed(context, SuitFriendClientGameTest.class);
				keepsOn.awaitPassed(context, SuitFriendClientGameTest.class);
			}

			server.leave(context);
		}

		TestRun.recordPassed(getClass());
	}

	private static SecondGame start(ClientGameTestContext context, String folder, String name,
			InstalledServer server) {
		return SecondGame.start(context, TestRun.SUIT_FRIEND, Path.of(System.getProperty(folder)), name,
				server.address());
	}

	private static void seeOnlyTheOtherLight(ClientGameTestContext context, Consumer<String> command,
			SecondGame takesOff) {
		command.accept("tp " + FIRST_PLAYER + " 0.5 " + FLOOR + " -7.5 0 15");
		command.accept("tp " + TAKES_OFF + " " + middle(TAKES_OFF_AT) + " 180 0");
		command.accept("tp " + KEEPS_ON + " " + middle(KEEPS_ON_AT) + " 180 0");
		context.waitFor(client -> client.player.getZ() < -7 && client.level.players().size() == 3);

		for (String wearer : new String[] {TAKES_OFF, KEEPS_ON}) {
			command.accept("item replace entity " + wearer + " armor.head with rubygear:ruby_helmet");
			command.accept("item replace entity " + wearer + " armor.chest with rubygear:ruby_chestplate");
			command.accept("item replace entity " + wearer + " armor.legs with rubygear:ruby_leggings");
			command.accept("item replace entity " + wearer + " armor.feet with rubygear:ruby_boots");
		}

		context.waitFor(client -> client.level.getRawBrightness(TAKES_OFF_AT, 0) == 15
				&& client.level.getRawBrightness(KEEPS_ON_AT, 0) == 15, 200);
		context.waitTicks(ONE_SECOND);
		context.takeScreenshot("two-suits-lit");

		takesOff.send("take-off", "");
		takesOff.await(context, "taken-off");
		context.waitTicks(ONE_SECOND);
		int lit = DarkCave.seenAt(context, KEEPS_ON_AT);
		StartupChecks.check(lit == 15, "The light level at the other wearer is " + lit);
		int[] seen = DarkCave.seen(context, KEEPS_ON_AT);
		context.takeScreenshot("one-suit-lit");

		// What one glowstone at the other wearer's place gives, with no suit worn anywhere.
		command.accept("clear " + KEEPS_ON);
		command.accept("tp " + KEEPS_ON + " 12.5 " + FLOOR + " -7.5");
		DarkCave.set(command, KEEPS_ON_AT, "glowstone");
		context.waitTicks(40);
		DarkCave.checkSame(DarkCave.seen(context, KEEPS_ON_AT), seen, KEEPS_ON_AT,
				"The player without a suit saw more than the one suit's light, or less");
	}

	private static String middle(BlockPos pos) {
		return (pos.getX() + 0.5) + " " + pos.getY() + " " + (pos.getZ() + 0.5);
	}
}
