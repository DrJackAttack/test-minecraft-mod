package io.github.drjackattack.rubygear.test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import io.github.drjackattack.rubygear.RubyGear;
import io.github.drjackattack.rubygear.registry.RubyItems;

/**
 * A survival player on a server crafts, fights, mines, enchants, repairs, and burns ruby gear, next to the diamond,
 * golden, and netherite items it is measured against. The player is a real server player (see {@link TestPlayer})
 * acting through the game's own menus, attacks, and block breaking.
 */
public class RubyGearServerGameTest {
	private static final BlockPos STAND = new BlockPos(1, 2, 1);
	private static final BlockPos WORK = new BlockPos(2, 2, 1);

	/** Ruby gear and the netherite item of the same kind. */
	private static final Map<Item, Item> NETHERITE = pairs(
			RubyItems.RUBY_SWORD, Items.NETHERITE_SWORD,
			RubyItems.RUBY_PICKAXE, Items.NETHERITE_PICKAXE,
			RubyItems.RUBY_AXE, Items.NETHERITE_AXE,
			RubyItems.RUBY_SHOVEL, Items.NETHERITE_SHOVEL,
			RubyItems.RUBY_HOE, Items.NETHERITE_HOE);
	private static final Map<Item, Item> DIAMOND = pairs(
			RubyItems.RUBY_SWORD, Items.DIAMOND_SWORD,
			RubyItems.RUBY_PICKAXE, Items.DIAMOND_PICKAXE,
			RubyItems.RUBY_AXE, Items.DIAMOND_AXE,
			RubyItems.RUBY_SHOVEL, Items.DIAMOND_SHOVEL,
			RubyItems.RUBY_HOE, Items.DIAMOND_HOE);
	private static final Map<Item, Item> GOLDEN = pairs(
			RubyItems.RUBY_SWORD, Items.GOLDEN_SWORD,
			RubyItems.RUBY_PICKAXE, Items.GOLDEN_PICKAXE,
			RubyItems.RUBY_AXE, Items.GOLDEN_AXE,
			RubyItems.RUBY_SHOVEL, Items.GOLDEN_SHOVEL,
			RubyItems.RUBY_HOE, Items.GOLDEN_HOE);
	private static final List<Item> RUBY_GEAR = List.copyOf(NETHERITE.keySet());

	/** A block suited to each tool, as a player would mine with it. */
	private static final Map<Item, Block> SUITED_BLOCK = pairs(
			RubyItems.RUBY_PICKAXE, Blocks.DEEPSLATE,
			RubyItems.RUBY_AXE, Blocks.OAK_LOG,
			RubyItems.RUBY_SHOVEL, Blocks.DIRT,
			RubyItems.RUBY_HOE, Blocks.HAY_BLOCK);

	// Cites TOR-03-kyOgeB7
	@GameTest
	public void craftingTableMakesEachPieceFromRubiesAndSticks(GameTestHelper helper) {
		// The diamond item's shape, with X for a ruby and # for a stick, and the amounts the requirement lists.
		record Shape(Item item, String[] rows, int rubies, int sticks) {
		}

		List<Shape> shapes = List.of(
				new Shape(RubyItems.RUBY_SWORD, new String[] {" X ", " X ", " # "}, 2, 1),
				new Shape(RubyItems.RUBY_PICKAXE, new String[] {"XXX", " # ", " # "}, 3, 2),
				new Shape(RubyItems.RUBY_AXE, new String[] {"XX ", "X# ", " # "}, 3, 2),
				new Shape(RubyItems.RUBY_SHOVEL, new String[] {" X ", " # ", " # "}, 1, 2),
				new Shape(RubyItems.RUBY_HOE, new String[] {"XX ", " # ", " # "}, 2, 2));

		floor(helper);
		helper.setBlock(WORK, Blocks.CRAFTING_TABLE);
		TestPlayer tester = TestPlayer.join(helper, STAND);
		ServerPlayer player = tester.player();
		TestPlayer.useBlock(helper, player, WORK);
		helper.assertTrue(player.containerMenu instanceof CraftingMenu,
				"Using the crafting table opened no crafting grid");

		for (Shape shape : shapes) {
			int rubies = 0;
			int sticks = 0;

			for (int row = 0; row < 3; row++) {
				for (int column = 0; column < 3; column++) {
					char cell = shape.rows()[row].charAt(column);
					int slot = 1 + row * 3 + column;

					if (cell == 'X') {
						TestPlayer.put(player, slot, new ItemStack(RubyItems.RUBY));
						rubies++;
					} else if (cell == '#') {
						TestPlayer.put(player, slot, new ItemStack(Items.STICK));
						sticks++;
					}
				}
			}

			String name = new ItemStack(shape.item()).getHoverName().getString();
			helper.assertTrue(rubies == shape.rubies() && sticks == shape.sticks(),
					name + ": the shape holds " + rubies + " rubies and " + sticks + " sticks");
			ItemStack made = TestPlayer.take(player, CraftingMenu.RESULT_SLOT);
			helper.assertTrue(made.getItem() == shape.item() && made.getCount() == 1,
					"The crafting table made " + made + " from " + rubies + " rubies and " + sticks
							+ " sticks in the diamond shape, not one " + name);

			for (int slot = 1; slot <= 9; slot++) {
				ItemStack left = player.containerMenu.getSlot(slot).getItem();
				helper.assertTrue(left.isEmpty(), "Crafting the " + name + " left " + left + " in the grid");
			}
		}

		TestPlayer.leave(helper, player);
		helper.succeed();
	}

	// Cites TOR-03-Z7XcPOR
	@GameTest
	public void pickingUpARubyUnlocksAllFiveRecipes(GameTestHelper helper) {
		floor(helper);
		TestPlayer tester = TestPlayer.join(helper, STAND);
		ServerPlayer player = tester.player();
		List<ResourceKey<Recipe<?>>> recipes = RUBY_GEAR.stream()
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

	// Cites TOR-03-fXbGxwE
	@GameTest(maxTicks = 600)
	public void rubyGearHitsLikeNetherite(GameTestHelper helper) {
		floor(helper);
		TestPlayer tester = TestPlayer.join(helper, STAND);
		ServerPlayer player = tester.player();
		List<Item> order = new ArrayList<>();
		NETHERITE.forEach((ruby, netherite) -> {
			order.add(ruby);
			order.add(netherite);
		});
		Map<Item, Float> damage = new LinkedHashMap<>();
		Map<Item, Integer> rechargeTicks = new LinkedHashMap<>();

		// For each item: hold it until fully charged, hit a fresh iron golem, then count the ticks until the next
		// full-strength hit is ready.
		int[] state = {0, 0, -1}; // item index, ticks held, ticks since the hit (-1 before it)
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(order.getFirst()));

		tester.afterEachTick(() -> {
			if (state[0] >= order.size()) {
				return;
			}

			Item item = order.get(state[0]);

			if (state[2] < 0) {
				state[1]++;

				if (state[1] >= 40) {
					helper.assertTrue(player.getAttackStrengthScale(0.5F) >= 1.0F,
							name(item) + " is not fully charged after 40 ticks");
					IronGolem golem = helper.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM, new BlockPos(4, 2, 4));
					float before = golem.getHealth();
					player.attack(golem);
					damage.put(item, before - golem.getHealth());
					golem.discard();
					state[2] = 0;
				}
			} else {
				state[2]++;

				if (player.getAttackStrengthScale(0.0F) >= 1.0F) {
					rechargeTicks.put(item, state[2]);
					state[0]++;
					state[1] = 0;
					state[2] = -1;

					if (state[0] < order.size()) {
						player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(order.get(state[0])));
					}
				}
			}
		});

		helper.succeedWhen(() -> {
			helper.assertTrue(state[0] >= order.size(), "Still hitting: " + damage.size() + " of " + order.size());

			for (Map.Entry<Item, Item> pair : NETHERITE.entrySet()) {
				Item ruby = pair.getKey();
				Item netherite = pair.getValue();
				helper.assertTrue(damage.get(ruby) > 0 && damage.get(ruby).equals(damage.get(netherite)),
						name(ruby) + " did " + damage.get(ruby) + " damage, " + name(netherite) + " "
								+ damage.get(netherite));
				helper.assertTrue(rechargeTicks.get(ruby).equals(rechargeTicks.get(netherite)),
						name(ruby) + " was ready again after " + rechargeTicks.get(ruby) + " ticks, " + name(netherite)
								+ " after " + rechargeTicks.get(netherite));
			}

			TestPlayer.leave(helper, player);
		});
	}

	// Cites TOR-03-EHaFvyt
	@GameTest
	public void rubyToolsMineAsFastAsNetherite(GameTestHelper helper) {
		floor(helper);
		TestPlayer tester = TestPlayer.join(helper, STAND);
		ServerPlayer player = tester.player();

		for (Map.Entry<Item, Block> entry : SUITED_BLOCK.entrySet()) {
			Item ruby = entry.getKey();
			Item netherite = NETHERITE.get(ruby);
			Block block = entry.getValue();
			int rubyTicks = ticksToBreak(helper, player, ruby, block);
			int netheriteTicks = ticksToBreak(helper, player, netherite, block);
			helper.assertTrue(rubyTicks == netheriteTicks, name(ruby) + " takes " + rubyTicks + " ticks to break "
					+ block.getName().getString() + ", " + name(netherite) + " " + netheriteTicks);
			helper.assertTrue(rubyTicks < ticksToBreak(helper, player, Items.AIR, block),
					name(ruby) + " mines " + block.getName().getString() + " no faster than a bare hand");
		}

		TestPlayer.leave(helper, player);
		helper.succeed();
	}

	// Cites TOR-03-Fh98EXE
	@GameTest(maxTicks = 400)
	public void rubyPickaxeCollectsWhatNetheritePickaxeCollects(GameTestHelper helper) {
		floor(helper);
		TestPlayer tester = TestPlayer.join(helper, STAND);
		ServerPlayer player = tester.player();
		Set<Block> compared = new HashSet<>();
		Set<String> notStandingAlone = new TreeSet<>();

		for (Block block : BuiltInRegistries.BLOCK) {
			BlockState state = block.defaultBlockState();

			if (!state.is(BlockTags.MINEABLE_WITH_PICKAXE) || !state.requiresCorrectToolForDrops()) {
				continue;
			}

			// Drops can be random (gilded blackstone sometimes drops gold nuggets), so each block is mined until the
			// two pickaxes have dropped the same kinds of item, up to 200 times each.
			Set<Item> rubyDrops = new TreeSet<>(RubyGearServerGameTest::compare);
			Set<Item> netheriteDrops = new TreeSet<>(RubyGearServerGameTest::compare);
			boolean placed = true;

			for (int attempt = 0; attempt < 200 && placed; attempt++) {
				List<ItemStack> ruby = mine(helper, player, RubyItems.RUBY_PICKAXE, state);
				List<ItemStack> netherite = mine(helper, player, Items.NETHERITE_PICKAXE, state);

				if (ruby == null || netherite == null) {
					placed = false;
				} else {
					ruby.forEach(stack -> rubyDrops.add(stack.getItem()));
					netherite.forEach(stack -> netheriteDrops.add(stack.getItem()));

					if (rubyDrops.equals(netheriteDrops)) {
						break;
					}
				}
			}

			if (!placed) {
				notStandingAlone.add(BuiltInRegistries.BLOCK.getKey(block).toString());
				continue;
			}

			compared.add(block);
			helper.assertTrue(rubyDrops.equals(netheriteDrops), block.getName().getString() + " dropped " + rubyDrops
					+ " for a Ruby Pickaxe and " + netheriteDrops + " for a netherite pickaxe");
		}

		helper.assertTrue(compared.contains(Blocks.OBSIDIAN) && compared.contains(Blocks.ANCIENT_DEBRIS),
				"Obsidian and ancient debris were not both mined");
		helper.assertTrue(compared.size() > 50, "Only " + compared.size() + " blocks were compared");
		RubyGear.LOGGER.info("Ruby Pickaxe test: compared {} blocks; these cannot stand alone in the test area: {}",
				compared.size(), notStandingAlone);
		TestPlayer.leave(helper, player);
		helper.succeed();
	}

	// Cites TOR-03-3CnRvjW
	@GameTest(maxTicks = 400)
	public void rubyGearEnchantsLikeGoldAndBetterThanNetherite(GameTestHelper helper) {
		final int times = 1000;
		BlockPos table = new BlockPos(3, 1, 3);
		helper.setBlock(table.below(), Blocks.STONE);
		helper.setBlock(table, Blocks.ENCHANTING_TABLE);
		int shelves = 0;

		for (BlockPos offset : EnchantingTableBlock.BOOKSHELF_OFFSETS) {
			if (shelves < 15) {
				helper.setBlock(table.offset(offset), Blocks.BOOKSHELF);
				shelves++;
			}
		}

		TestPlayer tester = TestPlayer.join(helper, table.west());
		ServerPlayer player = tester.player();
		TestPlayer.useBlock(helper, player, table);
		helper.assertTrue(player.containerMenu instanceof EnchantmentMenu, "Using the enchanting table opened nothing");

		Map<Item, Double> average = new LinkedHashMap<>();

		for (Item ruby : RUBY_GEAR) {
			for (Item item : List.of(ruby, GOLDEN.get(ruby), NETHERITE.get(ruby))) {
				long total = 0;

				for (int i = 0; i < times; i++) {
					player.setExperienceLevels(30);
					TestPlayer.put(player, 0, new ItemStack(item));
					TestPlayer.put(player, 1, new ItemStack(Items.LAPIS_LAZULI, 3));
					EnchantmentMenu menu = (EnchantmentMenu) player.containerMenu;
					helper.assertTrue(menu.costs[2] == 30,
							"With 15 bookshelves the highest offer for " + name(item) + " is level " + menu.costs[2]);
					helper.assertTrue(menu.clickMenuButton(player, 2), "The highest offer for " + name(item)
							+ " could not be taken");
					ItemStack enchanted = TestPlayer.take(player, 0);
					TestPlayer.take(player, 1);
					total += totalLevels(enchanted.getEnchantments());
				}

				average.put(item, total / (double) times);
			}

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

		TestPlayer.leave(helper, player);
		helper.succeed();
	}

	// Cites TOR-03-qNymktZ
	@GameTest(maxTicks = 400)
	public void rubyGearLastsAsLongAsDiamondAndLessThanNetherite(GameTestHelper helper) {
		floor(helper);
		TestPlayer tester = TestPlayer.join(helper, STAND);
		ServerPlayer player = tester.player();

		for (Item ruby : RUBY_GEAR) {
			int rubyUses = usesUntilBroken(helper, player, ruby, ruby);
			int diamondUses = usesUntilBroken(helper, player, DIAMOND.get(ruby), ruby);
			int netheriteUses = usesUntilBroken(helper, player, NETHERITE.get(ruby), ruby);
			String report = name(ruby) + " broke after " + rubyUses + " uses, " + name(DIAMOND.get(ruby)) + " after "
					+ diamondUses + ", " + name(NETHERITE.get(ruby)) + " after " + netheriteUses;
			helper.assertTrue(rubyUses == diamondUses, report);
			helper.assertTrue(netheriteUses > rubyUses, report);
		}

		TestPlayer.leave(helper, player);
		helper.succeed();
	}

	// Cites TOR-03-F6TacfK
	@GameTest
	public void anvilRepairsRubyGearWithRubiesKeepingEnchantments(GameTestHelper helper) {
		floor(helper);
		helper.setBlock(WORK, Blocks.ANVIL);
		TestPlayer tester = TestPlayer.join(helper, STAND);
		ServerPlayer player = tester.player();
		Holder<Enchantment> unbreaking = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
				.getOrThrow(Enchantments.UNBREAKING);

		for (Item ruby : RUBY_GEAR) {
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

	// Cites TOR-03-KCokYKS
	@GameTest(maxTicks = 200)
	public void rubiesAndRubyGearBurnInLava(GameTestHelper helper) {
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

		List<Item> items = new ArrayList<>(RUBY_GEAR);
		items.addFirst(RubyItems.RUBY);
		List<ItemEntity> dropped = new ArrayList<>();
		ServerLevel level = helper.getLevel();
		AABB area = new AABB(helper.absolutePos(BlockPos.ZERO)).inflate(10);

		for (Item item : items) {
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
			for (Item item : items) {
				helper.assertTrue(!player.getInventory().contains(new ItemStack(item)),
						"The player picked the dropped " + name(item) + " back up");
			}

			TestPlayer.leave(helper, player);
		});
	}

	/** Puts a stone floor under the test area, at height 1. */
	private static void floor(GameTestHelper helper) {
		for (int x = 0; x < 8; x++) {
			for (int z = 0; z < 8; z++) {
				helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
			}
		}
	}

	/** The ticks a player holding item needs to break block, by the game's own mining progress per tick. */
	private static int ticksToBreak(GameTestHelper helper, ServerPlayer player, Item item, Block block) {
		helper.setBlock(WORK, block);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
		player.setOnGround(true);
		BlockPos pos = helper.absolutePos(WORK);
		float perTick = helper.getLevel().getBlockState(pos).getDestroyProgress(player, helper.getLevel(), pos);
		helper.setBlock(WORK, Blocks.AIR);
		return (int) Math.ceil(1.0F / perTick);
	}

	/** Places state, has the player break it holding pickaxe, and gathers the drops; null if state cannot stand. */
	private static List<ItemStack> mine(GameTestHelper helper, ServerPlayer player, Item pickaxe, BlockState state) {
		ServerLevel level = helper.getLevel();
		BlockPos pos = helper.absolutePos(WORK);
		AABB around = new AABB(pos).inflate(3);
		helper.setBlock(WORK, Blocks.AIR);
		level.getEntitiesOfClass(ItemEntity.class, around).forEach(ItemEntity::discard);
		helper.setBlock(WORK, state);

		if (level.getBlockState(pos) != state) {
			return null;
		}

		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(pickaxe));
		player.gameMode.destroyBlock(pos);
		List<ItemStack> drops = level.getEntitiesOfClass(ItemEntity.class, around).stream()
				.map(entity -> entity.getItem().copy()).toList();
		level.getEntitiesOfClass(ItemEntity.class, around).forEach(ItemEntity::discard);
		helper.setBlock(WORK, Blocks.AIR);
		return drops;
	}

	/**
	 * The uses item lasts before it breaks. A sword is used by hitting a creature (healed between hits); a tool by
	 * mining the block suited to the ruby tool of its kind.
	 */
	private static int usesUntilBroken(GameTestHelper helper, ServerPlayer player, Item item, Item ruby) {
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
		ServerLevel level = helper.getLevel();
		BlockPos pos = helper.absolutePos(WORK);
		AABB around = new AABB(pos).inflate(3);
		IronGolem golem = ruby == RubyItems.RUBY_SWORD
				? helper.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM, new BlockPos(4, 2, 4)) : null;
		int uses = 0;

		while (!player.getMainHandItem().isEmpty()) {
			helper.assertTrue(uses < 10_000, name(item) + " has not broken after 10,000 uses");

			if (golem != null) {
				golem.setHealth(golem.getMaxHealth());
				golem.damageCooldownTime = 0;
				player.attack(golem);
			} else {
				helper.setBlock(WORK, SUITED_BLOCK.get(ruby));
				helper.assertTrue(player.gameMode.destroyBlock(pos), name(item) + " could not break "
						+ SUITED_BLOCK.get(ruby).getName().getString());

				if (uses % 100 == 0) {
					level.getEntitiesOfClass(ItemEntity.class, around).forEach(ItemEntity::discard);
				}
			}

			uses++;
		}

		level.getEntitiesOfClass(ItemEntity.class, around).forEach(ItemEntity::discard);

		if (golem != null) {
			golem.discard();
		}

		return uses;
	}

	private static int totalLevels(ItemEnchantments enchantments) {
		int total = 0;

		for (Holder<Enchantment> enchantment : enchantments.keySet()) {
			total += enchantments.getLevel(enchantment);
		}

		return total;
	}

	private static int compare(Item a, Item b) {
		return BuiltInRegistries.ITEM.getKey(a).compareTo(BuiltInRegistries.ITEM.getKey(b));
	}

	private static String name(Item item) {
		return new ItemStack(item).getHoverName().getString();
	}

	@SuppressWarnings("unchecked")
	private static <K, V> Map<K, V> pairs(Object... keysAndValues) {
		Map<K, V> map = new LinkedHashMap<>();

		for (int i = 0; i < keysAndValues.length; i += 2) {
			map.put((K) keysAndValues[i], (V) keysAndValues[i + 1]);
		}

		return map;
	}
}
