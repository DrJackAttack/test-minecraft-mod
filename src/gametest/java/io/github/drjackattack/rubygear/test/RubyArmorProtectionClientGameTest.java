package io.github.drjackattack.rubygear.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.Vec3;

import io.github.drjackattack.rubygear.RubyGear;

/**
 * Given a player in survival mode wears a piece of ruby armor and then the netherite piece of the same kind, both
 * unenchanted, when the player takes the same hit while wearing each, then the player loses the same health and is
 * knocked back the same distance. The same hit with no armor costs more and pushes farther, so the hit is one armor
 * makes a difference to. It runs in a game window because only a player's own game moves them when they are hit.
 */
// Cites TOR-05-GxMzsbN
public class RubyArmorProtectionClientGameTest implements FabricClientGameTest {
	/** How far apart two knockback distances may be and still be the same, in blocks. */
	private static final double SAME_DISTANCE = 0.01;

	private record Hit(float healthLost, double pushed) {
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		if (TestRun.current() != TestRun.DEVELOPMENT) {
			return;
		}

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();
			world.getServer().runCommand("difficulty normal");
			world.getServer().runCommand("gamemode survival @a");
			world.getServer().runCommand("gamerule natural_health_regeneration false");
			world.getServer().runCommand("gamerule spawn_mobs false");
			// Night, so that the zombie does not burn.
			world.getServer().runCommand("time set midnight");
			world.getServer().runCommand(
					"summon zombie -1.5 -60 0.5 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Tags:[\"hitter\"]}");
			world.getServer().runCommand("tp @a 0.5 -60 0.5 -90 0");
			context.waitTicks(20);

			Hit bare = hit(context, world, "no armor", null);
			String[][] kinds = {{"head", "helmet"}, {"chest", "chestplate"}, {"legs", "leggings"}, {"feet", "boots"}};

			for (String[] kind : kinds) {
				EquipmentSlot slot = EquipmentSlot.byName(kind[0]);
				String wear = "item replace entity @a armor." + kind[0] + " with ";
				world.getServer().runCommand(wear + "rubygear:ruby_" + kind[1]);
				Hit ruby = hit(context, world, "ruby " + kind[1], slot);
				world.getServer().runCommand(wear + "netherite_" + kind[1]);
				Hit netherite = hit(context, world, "netherite " + kind[1], slot);
				world.getServer().runCommand(wear + "air");
				String report = "ruby " + kind[1] + " " + ruby + ", netherite " + netherite + ", no armor " + bare;

				StartupChecks.check(ruby.healthLost() == netherite.healthLost(), "Health lost differs: " + report);
				StartupChecks.check(Math.abs(ruby.pushed() - netherite.pushed()) < SAME_DISTANCE,
						"Knockback differs: " + report);
				StartupChecks.check(bare.healthLost() > ruby.healthLost() && bare.pushed() > ruby.pushed()
						+ SAME_DISTANCE, "The hit is no different with armor on: " + report);
			}
		}
	}

	/** Heals the player, puts them on the same spot, has the zombie hit them, and measures what it did. */
	private static Hit hit(ClientGameTestContext context, TestSingleplayerContext world, String wearing,
			EquipmentSlot slot) {
		world.getServer().runCommand("effect give @a instant_health 1 10");
		world.getServer().runCommand("tp @a 0.5 -60 0.5 -90 0");
		// Longer than the moment after a hit in which a player cannot be hurt again.
		context.waitTicks(40);
		context.waitFor(client -> client.player.onGround() && client.player.getHealth() == client.player.getMaxHealth()
				&& (slot == null ? client.player.getArmorValue() == 0
						: !client.player.getItemBySlot(slot).isEmpty() && client.player.getArmorValue() > 0));
		Vec3 before = context.computeOnClient(client -> client.player.position());

		world.getServer().runCommand("damage @p 10 minecraft:mob_attack by @e[tag=hitter,limit=1]");
		context.waitFor(client -> client.player.getHealth() < client.player.getMaxHealth());
		// Long enough for the push to be spent.
		context.waitTicks(40);
		Hit hit = context.computeOnClient(client -> new Hit(client.player.getMaxHealth() - client.player.getHealth(),
				client.player.position().subtract(before).horizontalDistance()));
		RubyGear.LOGGER.info("Protection test: with {}: {}", wearing, hit);
		return hit;
	}
}
