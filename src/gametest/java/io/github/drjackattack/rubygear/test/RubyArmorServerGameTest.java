package io.github.drjackattack.rubygear.test;

import static io.github.drjackattack.rubygear.test.TestArea.floor;
import static io.github.drjackattack.rubygear.test.TestArea.name;
import static io.github.drjackattack.rubygear.test.TestArea.pairs;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import io.github.drjackattack.rubygear.RubyGear;
import io.github.drjackattack.rubygear.registry.RubyItems;

/**
 * A survival player on a server crafts, enchants, wears out, repairs, and burns ruby armor, next to the diamond,
 * golden, and netherite pieces it is measured against. The player is a real server player (see {@link TestPlayer}).
 */
public class RubyArmorServerGameTest {
	private static final BlockPos STAND = new BlockPos(1, 2, 1);
	private static final BlockPos WORK = new BlockPos(2, 2, 1);

	private static final List<Item> RUBY_ARMOR = List.of(RubyItems.RUBY_HELMET, RubyItems.RUBY_CHESTPLATE,
			RubyItems.RUBY_LEGGINGS, RubyItems.RUBY_BOOTS);
	private static final Map<Item, Item> DIAMOND = pairs(
			RubyItems.RUBY_HELMET, Items.DIAMOND_HELMET,
			RubyItems.RUBY_CHESTPLATE, Items.DIAMOND_CHESTPLATE,
			RubyItems.RUBY_LEGGINGS, Items.DIAMOND_LEGGINGS,
			RubyItems.RUBY_BOOTS, Items.DIAMOND_BOOTS);
	private static final Map<Item, Item> GOLDEN = pairs(
			RubyItems.RUBY_HELMET, Items.GOLDEN_HELMET,
			RubyItems.RUBY_CHESTPLATE, Items.GOLDEN_CHESTPLATE,
			RubyItems.RUBY_LEGGINGS, Items.GOLDEN_LEGGINGS,
			RubyItems.RUBY_BOOTS, Items.GOLDEN_BOOTS);
	private static final Map<Item, Item> NETHERITE = pairs(
			RubyItems.RUBY_HELMET, Items.NETHERITE_HELMET,
			RubyItems.RUBY_CHESTPLATE, Items.NETHERITE_CHESTPLATE,
			RubyItems.RUBY_LEGGINGS, Items.NETHERITE_LEGGINGS,
			RubyItems.RUBY_BOOTS, Items.NETHERITE_BOOTS);

	// Cites TOR-05-99otP9O
	@GameTest
	public void craftingTableMakesEachPieceFromRubies(GameTestHelper helper) {
		// The diamond piece's shape, with X for a ruby, and the amounts the requirement lists.
		record Shape(Item item, String[] rows, int rubies) {
		}

		List<Shape> shapes = List.of(
				new Shape(RubyItems.RUBY_HELMET, new String[] {"XXX", "X X", "   "}, 5),
				new Shape(RubyItems.RUBY_CHESTPLATE, new String[] {"X X", "XXX", "XXX"}, 8),
				new Shape(RubyItems.RUBY_LEGGINGS, new String[] {"XXX", "X X", "X X"}, 7),
				new Shape(RubyItems.RUBY_BOOTS, new String[] {"X X", "X X", "   "}, 4));

		floor(helper);
		helper.setBlock(WORK, Blocks.CRAFTING_TABLE);
		TestPlayer tester = TestPlayer.join(helper, STAND);
		ServerPlayer player = tester.player();
		TestPlayer.useBlock(helper, player, WORK);
		helper.assertTrue(player.containerMenu instanceof CraftingMenu,
				"Using the crafting table opened no crafting grid");

		for (Shape shape : shapes) {
			int rubies = 0;

			for (int row = 0; row < 3; row++) {
				for (int column = 0; column < 3; column++) {
					if (shape.rows()[row].charAt(column) == 'X') {
						TestPlayer.put(player, 1 + row * 3 + column, new ItemStack(RubyItems.RUBY));
						rubies++;
					}
				}
			}

			String name = name(shape.item());
			helper.assertTrue(rubies == shape.rubies(), name + ": the shape holds " + rubies + " rubies");
			ItemStack made = TestPlayer.take(player, CraftingMenu.RESULT_SLOT);
			helper.assertTrue(made.getItem() == shape.item() && made.getCount() == 1, "The crafting table made " + made
					+ " from " + rubies + " rubies in the diamond shape, not one " + name);

			for (int slot = 1; slot <= 9; slot++) {
				ItemStack left = player.containerMenu.getSlot(slot).getItem();
				helper.assertTrue(left.isEmpty(), "Crafting the " + name + " left " + left + " in the grid");
			}
		}

		TestPlayer.leave(helper, player);
		helper.succeed();
	}

	// Cites TOR-05-gpmGIdw
	@GameTest
	public void pickingUpARubyUnlocksAllFourArmorRecipes(GameTestHelper helper) {
		floor(helper);
		TestPlayer tester = TestPlayer.join(helper, STAND);
		ServerPlayer player = tester.player();
		List<ResourceKey<Recipe<?>>> recipes = RUBY_ARMOR.stream()
				.map(item -> ResourceKey.create(Registries.RECIPE, BuiltInRegistries.ITEM.getKey(item)))
				.toList();

		helper.assertTrue(!player.getInventory().contains(new ItemStack(RubyItems.RUBY)),
				"The new player already holds a Ruby");

		for (ResourceKey<Recipe<?>> recipe : recipes) {
			helper.assertTrue(!player.getRecipeBook().contains(recipe),
					"The new player already has the recipe " + recipe.identifier());
		}

		// A Ruby lies at the player's feet; the player walks over it and picks it up.
		ItemEntity ruby = new ItemEntity(helper.getLevel(), player.getX(), player.getY(), player.getZ(),
				new ItemStack(RubyItems.RUBY));
		ruby.setNoPickUpDelay();
		helper.getLevel().addFreshEntity(ruby);

		helper.succeedWhen(() -> {
			helper.assertTrue(player.getInventory().contains(new ItemStack(RubyItems.RUBY)),
					"The player has not picked up the Ruby");

			for (ResourceKey<Recipe<?>> recipe : recipes) {
				helper.assertTrue(player.getRecipeBook().contains(recipe),
						"After picking up a Ruby, the recipe book does not offer " + recipe.identifier());
			}

			TestPlayer.leave(helper, player);
		});
	}

	// Cites TOR-05-DEwkqvP
	@GameTest(maxTicks = 400)
	public void rubyArmorEnchantsLikeGoldAndBetterThanNetherite(GameTestHelper helper) {
		List<Item> enchanted = RUBY_ARMOR.stream()
				.flatMap(ruby -> Stream.of(ruby, GOLDEN.get(ruby), NETHERITE.get(ruby)))
				.toList();
		Map<Item, Double> average = TestArea.averageEnchantmentLevels(helper, enchanted, 1000);

		for (Item ruby : RUBY_ARMOR) {
			double rubyAverage = average.get(ruby);
			double goldAverage = average.get(GOLDEN.get(ruby));
			double netheriteAverage = average.get(NETHERITE.get(ruby));
			String report = String.format("%s averaged %.2f enchantment levels, %s %.2f, %s %.2f", name(ruby),
					rubyAverage, name(GOLDEN.get(ruby)), goldAverage, name(NETHERITE.get(ruby)), netheriteAverage);
			RubyGear.LOGGER.info("Enchanting test: {}", report);
			helper.assertTrue(Math.abs(rubyAverage - goldAverage) <= 0.05 * goldAverage,
					report + ": not within 5% of gold");
			helper.assertTrue(rubyAverage > netheriteAverage, report + ": not above netherite");
		}

		helper.succeed();
	}

	// Cites TOR-05-EISCf7w
	@GameTest(maxTicks = 400)
	public void rubyArmorWearsLikeDiamondAndLessThanNetherite(GameTestHelper helper) {
		floor(helper);
		TestPlayer tester = TestPlayer.join(helper, STAND);
		ServerPlayer player = tester.player();
		TestPlayer.finishLoading(player);
		Zombie zombie = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(3, 2, 1));

		for (Item ruby : RUBY_ARMOR) {
			int rubyHits = hitsUntilBroken(helper, player, zombie, ruby);
			int diamondHits = hitsUntilBroken(helper, player, zombie, DIAMOND.get(ruby));
			int netheriteHits = hitsUntilBroken(helper, player, zombie, NETHERITE.get(ruby));
			String report = name(ruby) + " broke after " + rubyHits + " hits, " + name(DIAMOND.get(ruby)) + " after "
					+ diamondHits + ", " + name(NETHERITE.get(ruby)) + " after " + netheriteHits;
			RubyGear.LOGGER.info("Wear test: {}", report);
			helper.assertTrue(rubyHits == diamondHits, report);
			helper.assertTrue(netheriteHits > rubyHits, report);
		}

		zombie.discard();
		TestPlayer.leave(helper, player);
		helper.succeed();
	}

	// Cites TOR-05-VOaFAX2
	@GameTest
	public void anvilRepairsRubyArmorWithRubiesKeepingEnchantments(GameTestHelper helper) {
		floor(helper);
		helper.setBlock(WORK, Blocks.ANVIL);
		TestPlayer tester = TestPlayer.join(helper, STAND);
		ServerPlayer player = tester.player();
		Holder<Enchantment> unbreaking = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
				.getOrThrow(Enchantments.UNBREAKING);

		for (Item ruby : RUBY_ARMOR) {
			helper.setBlock(WORK, Blocks.ANVIL);
			TestPlayer.useBlock(helper, player, WORK);
			helper.assertTrue(player.containerMenu instanceof AnvilMenu, "Using the anvil opened nothing");

			ItemStack worn = new ItemStack(ruby);
			worn.enchant(unbreaking, 3);
			worn.setDamageValue(worn.getMaxDamage() * 3 / 4);
			ItemEnchantments enchantmentsBefore = worn.getEnchantments();
			int wearBefore = worn.getDamageValue();
			player.setExperienceLevels(30);

			TestPlayer.put(player, 0, worn);
			TestPlayer.put(player, 1, new ItemStack(RubyItems.RUBY, 4));
			ItemStack repaired = TestPlayer.take(player, 2);

			helper.assertTrue(repaired.getItem() == ruby, "The anvil gave " + repaired + " for a worn " + name(ruby)
					+ " and rubies");
			helper.assertTrue(repaired.getDamageValue() < wearBefore, name(ruby) + " still has wear "
					+ repaired.getDamageValue() + " of " + wearBefore + " after the repair");
			helper.assertTrue(repaired.getEnchantments().equals(enchantmentsBefore), name(ruby) + " had "
					+ enchantmentsBefore + " before the repair and " + repaired.getEnchantments() + " after");
			player.closeContainer();
		}

		TestPlayer.leave(helper, player);
		helper.succeed();
	}

	// Cites TOR-05-5dYbbdf
	@GameTest(maxTicks = 200)
	public void rubyArmorBurnsInLava(GameTestHelper helper) {
		// A lava pool (x 2-4, z 2-4) in a stone floor; the player stands at its west edge looking down into it.
		for (int x = 0; x < 8; x++) {
			for (int z = 0; z < 8; z++) {
				boolean pool = x >= 2 && x <= 4 && z >= 2 && z <= 4;
				helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
				helper.setBlock(new BlockPos(x, 1, z), pool ? Blocks.LAVA : Blocks.STONE);
			}
		}

		TestPlayer tester = TestPlayer.join(helper, new BlockPos(1, 2, 3));
		ServerPlayer player = tester.player();
		player.setYRot(-90.0F);
		player.setXRot(40.0F);

		List<ItemEntity> dropped = new ArrayList<>();
		ServerLevel level = helper.getLevel();
		AABB area = new AABB(helper.absolutePos(BlockPos.ZERO)).inflate(10);

		for (Item item : RUBY_ARMOR) {
			player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
			Set<ItemEntity> before = new HashSet<>(level.getEntitiesOfClass(ItemEntity.class, area));
			player.drop(true);
			List<ItemEntity> now = level.getEntitiesOfClass(ItemEntity.class, area).stream()
					.filter(entity -> !before.contains(entity) && entity.getItem().is(item)).toList();
			helper.assertTrue(now.size() == 1, "Dropping the " + name(item) + " made " + now.size() + " items");
			dropped.addAll(now);
		}

		helper.succeedWhen(() -> {
			for (ItemEntity entity : dropped) {
				helper.assertTrue(entity.isRemoved(), "The dropped " + name(entity.getItem().getItem())
						+ " is still there, at " + entity.blockPosition());
			}

			// Gone because it burned, not because the player picked it back up.
			for (Item item : RUBY_ARMOR) {
				helper.assertTrue(!player.getInventory().contains(new ItemStack(item)),
						"The player picked the dropped " + name(item) + " back up");
			}

			TestPlayer.leave(helper, player);
		});
	}

	/** The zombie hits the player, who wears a new piece and is healed between hits, until the piece breaks. */
	private static int hitsUntilBroken(GameTestHelper helper, ServerPlayer player, Zombie zombie, Item item) {
		ItemStack piece = new ItemStack(item);
		EquipmentSlot slot = piece.get(DataComponents.EQUIPPABLE).slot();
		player.setItemSlot(slot, piece);
		int hits = 0;

		while (!player.getItemBySlot(slot).isEmpty()) {
			helper.assertTrue(hits < 10_000, name(item) + " has not broken after 10,000 hits");
			player.setHealth(player.getMaxHealth());
			player.damageCooldownTime = 0;
			helper.assertTrue(zombie.doHurtTarget(helper.getLevel(), player)
					&& player.getHealth() < player.getMaxHealth(), "Hit " + (hits + 1) + " did not land");
			hits++;
		}

		return hits;
	}
}
