package io.github.drjackattack.rubygear.test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import io.github.drjackattack.rubygear.registry.RubyBlocks;
import io.github.drjackattack.rubygear.registry.RubyItems;

/**
 * Given the game language is English, when the player looks at the Ruby, Ruby Ore, and Deepslate Ruby Ore in the
 * inventory and at each ore block placed in the world, then each shows its own English name and its own texture, not
 * the game's missing-texture pattern.
 */
// Cites TOR-02-UD3tbmb
public class RubyNamesAndLooksClientGameTest implements FabricClientGameTest {
	private static final String MISSING_TEXTURE = "minecraft:missingno";

	@Override
	public void runTest(ClientGameTestContext context) {
		if (TestRun.current() != TestRun.DEVELOPMENT) {
			return;
		}

		Map<Item, String> names = Map.of(
				RubyItems.RUBY, "Ruby",
				RubyItems.RUBY_ORE, "Ruby Ore",
				RubyItems.DEEPSLATE_RUBY_ORE, "Deepslate Ruby Ore");

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();
			String language = context.computeOnClient(client -> client.getLanguageManager().getSelected());
			StartupChecks.check(language.equals("en_us"), "The game language is " + language + ", not English");

			// In the inventory: each item's name and the texture its model draws.
			world.getServer().runCommand("gamemode creative @a");

			for (Item item : names.keySet()) {
				world.getServer().runCommand("give @a " + BuiltInRegistries.ITEM.getKey(item));
			}

			context.waitTicks(5);
			context.runOnClient(client -> {
				for (Map.Entry<Item, String> entry : names.entrySet()) {
					ItemStack stack = new ItemStack(entry.getKey());
					String shown = stack.getHoverName().getString();
					StartupChecks.check(shown.equals(entry.getValue()),
							"The inventory names " + entry.getValue() + " \"" + shown + "\"");
					String texture = itemTexture(client, stack);
					StartupChecks.check(!texture.equals(MISSING_TEXTURE),
							entry.getValue() + " shows the missing-texture pattern in the inventory");
					StartupChecks.check(texture.startsWith("rubygear:") || entry.getKey() != RubyItems.RUBY,
							"The Ruby shows " + texture + ", not its own texture");
				}
			});
			context.getInput().pressKey(options -> options.keyInventory);
			context.waitForScreen(CreativeModeInventoryScreen.class);
			context.takeScreenshot("ruby-items-in-inventory");
			context.setScreen(() -> null);

			// In the world: each ore block placed, then the textures its model draws.
			List<Block> ores = List.of(RubyBlocks.RUBY_ORE, RubyBlocks.DEEPSLATE_RUBY_ORE);
			world.getServer().runCommand("tp @a 0.5 -60 -2.5 0 15");

			for (int i = 0; i < ores.size(); i++) {
				world.getServer().runCommand("setblock " + (i * 2 - 1) + " -60 1 "
						+ BuiltInRegistries.BLOCK.getKey(ores.get(i)));
			}

			for (int i = 0; i < ores.size(); i++) {
				Block ore = ores.get(i);
				BlockPos pos = new BlockPos(i * 2 - 1, -60, 1);
				context.waitFor(client -> client.level.getBlockState(pos).is(ore));
			}

			world.getConnection().waitForChunksRender();

			for (int i = 0; i < ores.size(); i++) {
				Block ore = ores.get(i);
				BlockPos pos = new BlockPos(i * 2 - 1, -60, 1);
				String name = names.get(ore.asItem());
				Set<String> textures = context.computeOnClient(client -> placedBlockTextures(client, pos, ore));
				StartupChecks.check(!textures.contains(MISSING_TEXTURE),
						"The placed " + name + " shows the missing-texture pattern: " + textures);
				String overlay = "rubygear:block/" + BuiltInRegistries.BLOCK.getKey(ore).getPath() + "_overlay";
				StartupChecks.check(textures.contains(overlay),
						"The placed " + name + " draws " + textures + ", not its own texture " + overlay);
				StartupChecks.check(ore.getName().getString().equals(name),
						"The placed block is named \"" + ore.getName().getString() + "\", not " + name);
			}

			context.takeScreenshot("ruby-ores-placed");
		}
	}

	/** The texture the item's inventory model shows: the particle texture of its first layer. */
	private static String itemTexture(Minecraft client, ItemStack stack) {
		ItemStackRenderState state = new ItemStackRenderState();
		client.getItemModelResolver().updateForTopItem(state, stack, ItemDisplayContext.GUI, client.level, null, 0);
		Material.Baked particle = state.pickParticleMaterial(RandomSource.create(0));
		StartupChecks.check(particle != null, stack.getHoverName().getString() + " has no inventory model");
		return particle.sprite().contents().name().toString();
	}

	/** The textures drawn on every face of the block at pos, as the game shows it in the world. */
	private static Set<String> placedBlockTextures(Minecraft client, BlockPos pos, Block expected) {
		BlockState state = client.level.getBlockState(pos);
		StartupChecks.check(state.is(expected), "The world holds " + state + " at " + pos + ", not " + expected);

		BlockStateModel model = client.getModelManager().getBlockStateModelSet().get(state);
		StartupChecks.check(model != client.getModelManager().getBlockStateModelSet().missingModel(),
				expected.getName().getString() + " has no block model");

		List<BlockStateModelPart> parts = new ArrayList<>();
		model.collectParts(RandomSource.create(0), parts);
		Set<String> textures = new TreeSet<>();

		for (BlockStateModelPart part : parts) {
			for (Direction direction : Direction.values()) {
				for (BakedQuad quad : part.getQuads(direction)) {
					TextureAtlasSprite sprite = quad.materialInfo().sprite();
					textures.add(sprite.contents().name().toString());
				}
			}
		}

		return textures;
	}
}
