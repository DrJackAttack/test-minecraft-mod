package io.github.drjackattack.rubygear.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/**
 * Sets up what a person judges for TOR-02-KfFaNDK: Ruby Ore, Deepslate Ruby Ore, and both versions of redstone ore
 * side by side, lit by a torch, seen from a normal mining distance. Its screenshot goes with the checklist in
 * {@code tests/manual/TOR-02-KfFaNDK.md}; whether the ores are easy to tell apart is the person's call, not this
 * test's.
 */
// Cites TOR-02-KfFaNDK (in part)
public class RubyOreLooksClientGameTest implements FabricClientGameTest {
	private static final String[] BLOCKS = {
		"minecraft:redstone_ore", "rubygear:ruby_ore",
		"minecraft:deepslate_redstone_ore", "rubygear:deepslate_ruby_ore",
	};

	@Override
	public void runTest(ClientGameTestContext context) {
		if (TestRun.current() != TestRun.DEVELOPMENT) {
			return;
		}

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();
			world.getServer().runCommand("gamemode spectator @a");
			// Night, so the torch is what lights the blocks, as underground.
			world.getServer().runCommand("time set midnight");

			for (int i = 0; i < BLOCKS.length; i++) {
				world.getServer().runCommand("setblock " + (i * 2 - 3) + " -60 3 " + BLOCKS[i]);
			}

			world.getServer().runCommand("setblock 0 -60 2 minecraft:torch");
			// About three blocks back, looking at the row: a normal mining distance.
			world.getServer().runCommand("tp @a 0.0 -59.4 -0.5 0 20");
			world.getConnection().waitForChunksRender();
			context.waitTicks(20);
			context.takeScreenshot("ruby-and-redstone-ore-by-torchlight");
		}
	}
}
