package io.github.drjackattack.rubygear.test;

import java.util.List;

import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.phys.AABB;

import io.github.drjackattack.rubygear.registry.RubyBlocks;
import io.github.drjackattack.rubygear.registry.RubyItems;

/**
 * A player in survival mode mines and smelts ruby ore on a server. The player is Fabric's FakePlayer: it breaks blocks
 * through the server's own player block-breaking path, so the held tool, its enchantments, the drops, and the
 * experience are the game's own.
 */
public class RubyOreServerGameTest {
	private static final BlockPos ORE = new BlockPos(1, 1, 1);
	private static final List<Block> RUBY_ORES = List.of(RubyBlocks.RUBY_ORE, RubyBlocks.DEEPSLATE_RUBY_ORE);
	private static final int FORTUNE_BLOCKS = 1000;

	// Cites TOR-02-nxxCcaK
	@GameTest
	public void ironPickaxeBreaksRubyOreAndDropsNothing(GameTestHelper helper) {
		FakePlayer player = survivalPlayer(helper, new ItemStack(Items.IRON_PICKAXE));

		for (Block ore : RUBY_ORES) {
			Mined mined = mine(helper, player, ore);
			helper.assertTrue(mined.broke(), name(ore) + " did not break with an iron pickaxe");
			helper.assertTrue(mined.items().isEmpty(),
					name(ore) + " dropped " + mined.items() + " with an iron pickaxe");
			helper.assertTrue(mined.experience() == 0,
					name(ore) + " gave " + mined.experience() + " experience with an iron pickaxe");
		}

		helper.succeed();
	}

	// Cites TOR-02-9cH14cw
	@GameTest
	public void pickaxeOfDiamondOrBetterDropsOneRubyAndDiamondExperience(GameTestHelper helper) {
		// The experience is random, so each ore is mined many times with each pickaxe.
		for (Item pickaxe : List.of(Items.DIAMOND_PICKAXE, Items.NETHERITE_PICKAXE, RubyItems.RUBY_PICKAXE)) {
			FakePlayer player = survivalPlayer(helper, new ItemStack(pickaxe));
			String with = " with an unenchanted " + new ItemStack(pickaxe).getHoverName().getString();

			for (int i = 0; i < 50; i++) {
				for (Block ore : RUBY_ORES) {
					Mined mined = mine(helper, player, ore);
					helper.assertTrue(mined.broke(), name(ore) + " did not break" + with);
					helper.assertTrue(mined.items().size() == 1 && mined.count(RubyItems.RUBY) == 1,
							name(ore) + " dropped " + mined.items() + with + ", not exactly one Ruby");
					helper.assertTrue(mined.experience() >= 3 && mined.experience() <= 7,
							name(ore) + " gave " + mined.experience() + " experience" + with + ", not 3 to 7");
				}
			}
		}

		helper.succeed();
	}

	// Cites TOR-02-gEglwHz
	@GameTest
	public void silkTouchPickaxeDropsTheOreItself(GameTestHelper helper) {
		ItemStack pickaxe = enchanted(helper, Items.DIAMOND_PICKAXE, Enchantments.SILK_TOUCH, 1);
		FakePlayer player = survivalPlayer(helper, pickaxe);

		for (Block ore : RUBY_ORES) {
			Mined mined = mine(helper, player, ore);
			helper.assertTrue(mined.broke(), name(ore) + " did not break with a Silk Touch pickaxe");
			helper.assertTrue(mined.items().size() == 1 && mined.items().getFirst().getItem() == ore.asItem()
					&& mined.items().getFirst().getCount() == 1,
					name(ore) + " dropped " + mined.items() + " with Silk Touch, not one block of itself");
			helper.assertTrue(mined.count(RubyItems.RUBY) == 0, name(ore) + " dropped a Ruby with Silk Touch");
			helper.assertTrue(mined.experience() == 0,
					name(ore) + " gave " + mined.experience() + " experience with Silk Touch");
		}

		helper.succeed();
	}

	// Cites TOR-02-pjsofQF
	@GameTest(maxTicks = 200)
	public void fortuneThreeGivesExtraRubiesAtTheDiamondRate(GameTestHelper helper) {
		FakePlayer player = survivalPlayer(helper, enchanted(helper, Items.DIAMOND_PICKAXE, Enchantments.FORTUNE, 3));
		int rubies = 0;
		int diamonds = 0;

		for (int i = 0; i < FORTUNE_BLOCKS; i++) {
			Block ore = RUBY_ORES.get(i % RUBY_ORES.size());
			int dropped = mine(helper, player, ore).count(RubyItems.RUBY);
			helper.assertTrue(dropped >= 1, name(ore) + " dropped no Ruby with Fortune III (block " + (i + 1) + ")");
			rubies += dropped;

			Block diamondOre = i % 2 == 0 ? Blocks.DIAMOND_ORE : Blocks.DEEPSLATE_DIAMOND_ORE;
			diamonds += mine(helper, player, diamondOre).count(Items.DIAMOND);
		}

		double rubiesPerBlock = rubies / (double) FORTUNE_BLOCKS;
		double diamondsPerBlock = diamonds / (double) FORTUNE_BLOCKS;
		double difference = Math.abs(rubiesPerBlock - diamondsPerBlock) / diamondsPerBlock;
		helper.assertTrue(difference <= 0.10, String.format(
				"With Fortune III, ruby ore gave %.3f rubies per block and diamond ore %.3f diamonds per block:"
						+ " %.1f%% apart",
				rubiesPerBlock, diamondsPerBlock, difference * 100));
		helper.succeed();
	}

	// Cites TOR-02-P03NUzM
	@GameTest(maxTicks = 400)
	public void furnaceSmeltsEachRubyOreIntoARuby(GameTestHelper helper) {
		BlockPos[] furnaces = {new BlockPos(1, 1, 1), new BlockPos(3, 1, 1)};

		for (int i = 0; i < furnaces.length; i++) {
			helper.setBlock(furnaces[i], Blocks.FURNACE.defaultBlockState().setValue(FurnaceBlock.FACING,
					Direction.NORTH));
			Container furnace = (Container) helper.getLevel().getBlockEntity(helper.absolutePos(furnaces[i]));
			furnace.setItem(0, new ItemStack(RUBY_ORES.get(i)));
			furnace.setItem(1, new ItemStack(Items.COAL));
		}

		helper.succeedWhen(() -> {
			for (int i = 0; i < furnaces.length; i++) {
				Container furnace = (Container) helper.getLevel().getBlockEntity(helper.absolutePos(furnaces[i]));
				ItemStack result = furnace.getItem(2);
				helper.assertTrue(result.getItem() == RubyItems.RUBY && result.getCount() == 1,
						"The furnace smelting " + name(RUBY_ORES.get(i)) + " holds " + result + ", not one Ruby");
				helper.assertTrue(furnace.getItem(0).isEmpty(), name(RUBY_ORES.get(i)) + " is still waiting to smelt");
			}
		});
	}

	private static FakePlayer survivalPlayer(GameTestHelper helper, ItemStack tool) {
		FakePlayer player = FakePlayer.get(helper.getLevel());
		player.setGameMode(GameType.SURVIVAL);
		player.setItemInHand(InteractionHand.MAIN_HAND, tool);
		BlockPos at = helper.absolutePos(ORE.above());
		player.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
		return player;
	}

	private static ItemStack enchanted(GameTestHelper helper, Item item, ResourceKey<Enchantment> enchantment,
			int level) {
		ItemStack stack = new ItemStack(item);
		stack.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(enchantment),
				level);
		return stack;
	}

	/** Places the block, has the player mine it, and gathers what appeared where it stood. */
	private static Mined mine(GameTestHelper helper, FakePlayer player, Block block) {
		helper.setBlock(ORE, block);
		BlockPos pos = helper.absolutePos(ORE);
		boolean broke = player.gameMode.destroyBlock(pos) && helper.getLevel().getBlockState(pos).isAir();

		ServerLevel level = helper.getLevel();
		AABB around = new AABB(pos).inflate(2);
		List<ItemStack> items = level.getEntitiesOfClass(ItemEntity.class, around).stream()
				.map(ItemEntity::getItem).map(ItemStack::copy).toList();
		int experience = level.getEntitiesOfClass(ExperienceOrb.class, around).stream()
				.mapToInt(ExperienceOrb::getValue).sum();

		level.getEntitiesOfClass(ItemEntity.class, around).forEach(entity -> entity.discard());
		level.getEntitiesOfClass(ExperienceOrb.class, around).forEach(entity -> entity.discard());
		player.getMainHandItem().setDamageValue(0);
		return new Mined(broke, items, experience);
	}

	private static String name(Block block) {
		return block.getName().getString();
	}

	private record Mined(boolean broke, List<ItemStack> items, int experience) {
		int count(Item item) {
			return items.stream().filter(stack -> stack.getItem() == item).mapToInt(ItemStack::getCount).sum();
		}
	}
}
