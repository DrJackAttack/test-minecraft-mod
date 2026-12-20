package io.github.drjackattack.rubygear.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import io.github.drjackattack.rubygear.registry.RubyItems;

/** A survival player on a server wears ruby armor in closed stone caves (see {@link TestPlayer}). */
public class RubySuitLightServerGameTest {
	/** The cave's air runs from 0 to this along x and z, and from 1 to 5 upward. */
	private static final int CAVE_END = 14;
	private static final BlockPos SPAWNER = new BlockPos(7, 1, 7);
	private static final BlockPos BESIDE = new BlockPos(7, 1, 5);
	private static final int FIVE_MINUTES = 5 * 60 * 20;
	private static final int ONE_SECOND = 20;

	/** What the spawner has done so far. */
	private static final class Watch {
		/** The times at which zombies appeared. */
		private int waves;
		private long suitOnSince = -1;
		private String lateZombies = "";
	}

	// Cites TOR-06-9ke6PXw
	@GameTest(maxTicks = 12000, padding = 24)
	public void fullSuitKeepsZombiesFromSpawning(GameTestHelper helper) {
		cave(helper);
		helper.setBlock(SPAWNER, Blocks.SPAWNER);
		helper.getBlockEntity(SPAWNER, SpawnerBlockEntity.class)
				.setEntityId(EntityTypes.ZOMBIE, helper.getLevel().getRandom());

		ServerPlayer player = TestPlayer.join(helper, BESIDE).player();
		TestPlayer.finishLoading(player);
		wear(player, EquipmentSlot.HEAD, new ItemStack(RubyItems.RUBY_HELMET));
		wear(player, EquipmentSlot.CHEST, new ItemStack(RubyItems.RUBY_CHESTPLATE));
		wear(player, EquipmentSlot.LEGS, new ItemStack(RubyItems.RUBY_LEGGINGS));

		Watch watch = new Watch();
		AABB cave = new AABB(Vec3.atCenterOf(helper.absolutePos(new BlockPos(0, 1, 0))),
				Vec3.atCenterOf(helper.absolutePos(new BlockPos(CAVE_END, 5, CAVE_END)))).inflate(1);
		helper.onEachTick(() -> {
			var zombies = helper.getLevel().getEntitiesOfClass(Zombie.class, cave);

			if (zombies.isEmpty()) {
				return;
			}

			watch.waves++;

			if (watch.suitOnSince >= 0 && helper.getTick() - watch.suitOnSince >= ONE_SECOND) {
				watch.lateZombies += zombies.size() + " after " + (helper.getTick() - watch.suitOnSince) + " ticks; ";
			}

			// Gone before they can hurt the player, and so that the spawner never reaches its most.
			zombies.forEach(Zombie::discard);
		});

		int[] wavesBefore = new int[1];
		helper.startSequence()
				.thenWaitUntil(() -> helper.assertTrue(watch.waves >= 2, "Zombies do not keep appearing"))
				.thenExecute(() -> {
					helper.assertTrue(light(helper, BESIDE) == 0, "The cave is not completely dark");
					ItemStack boots = new ItemStack(RubyItems.RUBY_BOOTS);
					player.setItemInHand(InteractionHand.MAIN_HAND, boots);
					player.gameMode.useItem(player, helper.getLevel(), boots, InteractionHand.MAIN_HAND);
					helper.assertTrue(player.getItemBySlot(EquipmentSlot.FEET).is(RubyItems.RUBY_BOOTS),
							"The boots did not go on");
					watch.suitOnSince = helper.getTick();
				})
				.thenIdle(FIVE_MINUTES)
				.thenExecute(() -> {
					helper.assertTrue(light(helper, BESIDE) == 15, "The suit gives no light");
					helper.assertTrue(watch.lateZombies.isEmpty(), "Zombies still appeared: " + watch.lateZombies);
					watch.suitOnSince = -1;
					wear(player, EquipmentSlot.FEET, ItemStack.EMPTY);
					wavesBefore[0] = watch.waves;
				})
				// The spawner still works: what kept the zombies away was the light.
				.thenWaitUntil(() -> helper.assertTrue(watch.waves > wavesBefore[0], "The spawner has stopped"))
				.thenExecute(() -> TestPlayer.leave(helper, player))
				.thenSucceed();
	}

	// Cites TOR-06-PSKCpRm
	@GameTest(maxTicks = 200, padding = 24)
	public void lightLeavesAPlaceWhenTheWearerStepsIntoAnotherWearersBlock(GameTestHelper helper) {
		cave(helper);
		// Opposite corners, too far apart for either suit's light to reach the other.
		BlockPos stays = new BlockPos(0, 1, 0);
		BlockPos leftBehind = new BlockPos(CAVE_END, 1, CAVE_END);
		ServerPlayer first = TestPlayer.join(helper, stays).player();
		ServerPlayer second = TestPlayer.join(helper, leftBehind).player();
		wearSuit(first);
		wearSuit(second);

		helper.startSequence()
				.thenIdle(60)
				.thenExecute(() -> {
					helper.assertTrue(light(helper, stays) == 15 && light(helper, leftBehind) == 15,
							"The suits give no light");
					Vec3 to = first.position();
					second.snapTo(to.x, to.y, to.z, 0.0F, 0.0F);
				})
				.thenIdle(ONE_SECOND)
				.thenExecute(() -> {
					helper.assertTrue(light(helper, stays) == 15, "The suits give no light where the players stand");
					helper.assertTrue(light(helper, leftBehind) == 0,
							"The light stayed where the second player was: " + light(helper, leftBehind));
					TestPlayer.leave(helper, first);
					TestPlayer.leave(helper, second);
				})
				.thenSucceed();
	}

	// Cites TOR-06-0bM0GDG
	@GameTest(maxTicks = 200, padding = 24)
	public void lightEndsWhenTheWearerLeavesTheServer(GameTestHelper helper) {
		cave(helper);
		ServerPlayer player = TestPlayer.join(helper, BESIDE).player();
		wearSuit(player);

		helper.startSequence()
				// Long enough for the sky's light to have left the new cave.
				.thenIdle(60)
				.thenExecute(() -> {
					helper.assertTrue(light(helper, BESIDE) == 15, "The suit gives no light");
					TestPlayer.leave(helper, player);
				})
				.thenIdle(ONE_SECOND)
				.thenExecute(() -> {
					for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, CAVE_END, 5, CAVE_END)) {
						helper.assertTrue(helper.getBlockState(pos).isAir(), "A block was left at " + pos);
						helper.assertTrue(light(helper, pos) == 0, "Light was left at " + pos);
					}
				})
				.thenSucceed();
	}

	/** A closed stone box with no light in it. */
	private static void cave(GameTestHelper helper) {
		for (BlockPos pos : BlockPos.betweenClosed(-1, 0, -1, CAVE_END + 1, 6, CAVE_END + 1)) {
			boolean wall = pos.getX() < 0 || pos.getX() > CAVE_END || pos.getZ() < 0 || pos.getZ() > CAVE_END
					|| pos.getY() < 1 || pos.getY() > 5;
			helper.setBlock(pos, wall ? Blocks.STONE : Blocks.AIR);
		}
	}

	private static void wearSuit(ServerPlayer player) {
		wear(player, EquipmentSlot.HEAD, new ItemStack(RubyItems.RUBY_HELMET));
		wear(player, EquipmentSlot.CHEST, new ItemStack(RubyItems.RUBY_CHESTPLATE));
		wear(player, EquipmentSlot.LEGS, new ItemStack(RubyItems.RUBY_LEGGINGS));
		wear(player, EquipmentSlot.FEET, new ItemStack(RubyItems.RUBY_BOOTS));
	}

	private static void wear(ServerPlayer player, EquipmentSlot slot, ItemStack stack) {
		player.setItemSlot(slot, stack);
	}

	private static int light(GameTestHelper helper, BlockPos pos) {
		return helper.getLevel().getRawBrightness(helper.absolutePos(pos), 0);
	}
}
