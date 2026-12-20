package io.github.drjackattack.rubygear.test;

import java.util.stream.Stream;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;

import io.github.drjackattack.rubygear.registry.RubyBlocks;
import io.github.drjackattack.rubygear.registry.RubyItems;

/**
 * The second of two players on a server, in a game of their own that {@link TwoPlayersClientGameTest} starts. When the
 * first player mines ruby ore, gives a worn and enchanted Ruby Sword away, swings each piece of ruby gear, and puts on
 * each piece of ruby armor, then this player sees the ore go and the Ruby drop, gets the same sword, and sees each item
 * and each worn piece with its own texture.
 */
// Cites TOR-04-Gs69jYs, TOR-04-FlFoXgz, TOR-04-P71Nw1n, TOR-05-F31gzCt
public class FriendClientGameTest implements FabricClientGameTest {
	private static final int WALK_TIMEOUT_TICKS = 400;
	/** The fewest ruby pixels a worn piece adds to the picture of the other player. */
	private static final int WORN_PIECE_PIXELS = 200;

	@Override
	public void runTest(ClientGameTestContext context) {
		if (TestRun.current() != TestRun.FRIEND) {
			return;
		}

		new InstalledMods(FabricLoader.getInstance().getGameDir()).holdOnlyFabricApiAndRubyGear();
		Signals signals = SecondGame.signalsFromSecondGame();

		try {
			InstalledServer.join(context, SecondGame.serverAddress());
			signals.send("joined");
			seeOreMined(context, signals);
			pickUpSword(context, signals);

			for (Item item : TwoPlayersClientGameTest.rubyGear()) {
				seeSwung(context, signals, item);
			}

			seeArmorWorn(context, signals);
			InstalledServer.disconnect(context);
			TestRun.recordPassed(getClass());
		} catch (RuntimeException | Error e) {
			signals.sendFailure(e);
			throw e;
		}
	}

	/** TOR-04-Gs69jYs */
	private static void seeOreMined(ClientGameTestContext context, Signals signals) {
		signals.await(context, "ore-placed");
		context.waitFor(client -> client.level.getBlockState(TwoPlayersClientGameTest.ORE).is(RubyBlocks.RUBY_ORE));
		Hands.lookAt(context, TwoPlayersClientGameTest.ORE);
		context.runOnClient(client -> StartupChecks.check(droppedItem(client, RubyItems.RUBY) == null,
				"There is a Ruby on the ground before the ore is mined"));
		context.takeScreenshot("friend-sees-ore");
		signals.send("sees-ore");

		context.waitFor(client -> client.level.getBlockState(TwoPlayersClientGameTest.ORE).isAir()
				&& droppedItem(client, RubyItems.RUBY) != null, WALK_TIMEOUT_TICKS);
		// Time to draw the place without the block. The ore must still be gone then, and the Ruby still there.
		context.waitTicks(20);
		context.runOnClient(client -> {
			StartupChecks.check(client.level.getBlockState(TwoPlayersClientGameTest.ORE).isAir(), "The ore came back");
			ItemEntity ruby = droppedItem(client, RubyItems.RUBY);
			StartupChecks.check(ruby != null, "The Ruby is gone again");
			StartupChecks.check(ruby.position().closerThan(Vec3.atCenterOf(TwoPlayersClientGameTest.ORE), 2.0),
					"The Ruby is at " + ruby.position() + ", not where the ore was");
		});
		context.takeScreenshot("friend-sees-ruby-drop");
		signals.send("saw-ore-mined");
	}

	/** TOR-04-FlFoXgz */
	private static void pickUpSword(ClientGameTestContext context, Signals signals) {
		signals.await(context, "sword-dropped");
		context.waitFor(client -> droppedItem(client, RubyItems.RUBY_SWORD) != null || hasSword(client));
		context.getInput().holdKey(options -> options.keyUp);
		context.waitFor(client -> {
			ItemEntity sword = droppedItem(client, RubyItems.RUBY_SWORD);

			if (sword != null) {
				client.player.lookAt(EntityAnchorArgument.Anchor.EYES, sword.position());
			}

			return hasSword(client);
		}, WALK_TIMEOUT_TICKS);
		context.getInput().releaseKey(options -> options.keyUp);
		Hands.hold(context, RubyItems.RUBY_SWORD);
		context.takeScreenshot("friend-has-sword");
		signals.send("picked-up-sword",
				context.computeOnClient(client -> Hands.describe(client.player.getMainHandItem())));
	}

	private static boolean hasSword(Minecraft client) {
		return client.player.getInventory().countItem(RubyItems.RUBY_SWORD) == 1;
	}

	/** TOR-04-P71Nw1n: what this game draws in the other player's hand while that player's arm swings. */
	private static void seeSwung(ClientGameTestContext context, Signals signals, Item item) {
		String name = BuiltInRegistries.ITEM.getKey(item).getPath();
		signals.await(context, "swinging-" + name);
		context.waitFor(client -> {
			ArmedEntityRenderState drawn = drawnFirstPlayer(client);
			// Early in the swing the arm is easiest to tell from one at rest.
			return drawn.getMainHandItemStack().is(item) && drawn.swingAnimation > 0.2F && drawn.swingAnimation < 0.8F;
		});
		context.takeScreenshot("friend-sees-" + name);
		context.runOnClient(client -> {
			Material.Baked drawn = drawnFirstPlayer(client).getMainHandItemState()
					.pickParticleMaterial(RandomSource.create(0));
			StartupChecks.check(drawn != null, "Nothing is drawn for the " + name + " in the other player's hand");
			String texture = drawn.sprite().contents().name().toString();
			StartupChecks.check(texture.equals("rubygear:item/" + name),
					"The " + name + " in the other player's hand is drawn with " + texture);
		});
		signals.send("saw-" + name);
	}

	/** TOR-05-F31gzCt: what this game draws on the other player as they put on each piece of ruby armor. */
	private static void seeArmorWorn(ClientGameTestContext context, Signals signals) {
		signals.await(context, "armor-ready");
		// Without the HUD, so that only the world is in the picture.
		context.getInput().pressKey(options -> options.keyToggleGui);
		WornLooks.Colors bare = WornLooks.look(context, "friend-sees-no-armor");
		signals.send("saw-no-armor");

		for (Item item : TwoPlayersClientGameTest.rubyArmor()) {
			String name = BuiltInRegistries.ITEM.getKey(item).getPath();
			signals.await(context, "wearing-" + name);
			context.waitFor(client -> {
				HumanoidRenderState drawn = (HumanoidRenderState) drawnFirstPlayer(client);
				return Stream.of(drawn.headEquipment, drawn.chestEquipment, drawn.legsEquipment, drawn.feetEquipment)
						.anyMatch(stack -> stack.is(item));
			});
			WornLooks.Colors worn = WornLooks.look(context, "friend-sees-" + name);
			StartupChecks.check(worn.ruby() >= bare.ruby() + WORN_PIECE_PIXELS,
					"The worn " + name + " does not show on the other player: " + worn + ", before " + bare);
			StartupChecks.check(worn.missing() <= bare.missing(),
					"The worn " + name + " on the other player shows the missing-texture pattern: " + worn);
			signals.send("saw-" + name);
		}

		context.getInput().pressKey(options -> options.keyToggleGui);
	}

	/** The first player as this game is about to draw them. */
	private static ArmedEntityRenderState drawnFirstPlayer(Minecraft client) {
		for (Player player : client.level.players()) {
			if (player.getGameProfile().name().equals(TwoPlayersClientGameTest.FIRST_PLAYER)) {
				return (ArmedEntityRenderState) client.getEntityRenderDispatcher().extractEntity(player, 1.0F);
			}
		}

		throw new AssertionError("The other player is not in sight");
	}

	private static ItemEntity droppedItem(Minecraft client, Item item) {
		for (Entity entity : client.level.entitiesForRendering()) {
			if (entity instanceof ItemEntity dropped && dropped.getItem().is(item)) {
				return dropped;
			}
		}

		return null;
	}
}
