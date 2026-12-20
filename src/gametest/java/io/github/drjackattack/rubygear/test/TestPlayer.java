package io.github.drjackattack.rubygear.test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * A survival player who joins the test server as a real {@link ServerPlayer}, over an in-memory connection, the way the
 * game test framework's own mock player joins. Unlike Fabric's FakePlayer it opens menus, picks up items, earns recipes
 * and advancements, and recharges its attacks. The server runs a player's tick when its client reports one, so the
 * helper does that once per game tick for as long as the player is connected, and then runs the test's own per-tick
 * steps, in that order.
 */
final class TestPlayer {
	private final ServerPlayer player;
	private final List<Runnable> afterEachTick = new ArrayList<>();

	private TestPlayer(ServerPlayer player) {
		this.player = player;
	}

	ServerPlayer player() {
		return player;
	}

	/** Runs step on every game tick, right after the player's own tick. */
	void afterEachTick(Runnable step) {
		afterEachTick.add(step);
	}

	/** A new player (no recipes, no items) in survival mode, standing at pos in the test area, looking along +x. */
	static TestPlayer join(GameTestHelper helper, BlockPos pos) {
		CommonListenerCookie cookie = CommonListenerCookie.createInitial(
				new GameProfile(UUID.randomUUID(), "ruby-tester"), false);
		ServerPlayer player = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(), cookie.gameProfile(),
				cookie.clientInformation());
		Connection connection = new Connection(PacketFlow.SERVERBOUND);
		new EmbeddedChannel(connection);
		helper.getLevel().getServer().getPlayerList().placeNewPlayer(connection, player, cookie);

		player.setGameMode(GameType.SURVIVAL);
		Vec3 at = helper.absoluteVec(Vec3.atBottomCenterOf(pos));
		player.snapTo(at.x, at.y, at.z, -90.0F, 0.0F);
		player.setOnGround(true);
		TestPlayer testPlayer = new TestPlayer(player);
		helper.onEachTick(() -> {
			if (!player.hasDisconnected()) {
				player.doTick();
				List.copyOf(testPlayer.afterEachTick).forEach(Runnable::run);
			}
		});
		return testPlayer;
	}

	/**
	 * Tells the server that the player's game has loaded the world, as a real game does. Until then the server lets
	 * nothing hurt the player.
	 */
	static void finishLoading(ServerPlayer player) {
		player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
	}

	/** The player leaves the server. */
	static void leave(GameTestHelper helper, ServerPlayer player) {
		helper.getLevel().getServer().getPlayerList().remove(player);
		player.disconnect();
	}

	/** The player right-clicks the block at pos with an empty hand, as a player opens a crafting table or anvil. */
	static void useBlock(GameTestHelper helper, ServerPlayer player, BlockPos pos) {
		BlockPos absolute = helper.absolutePos(pos);
		player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		player.gameMode.useItemOn(player, helper.getLevel(), ItemStack.EMPTY, InteractionHand.MAIN_HAND,
				new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false));
	}

	/** The player carries stack onto a slot of the open menu and clicks it there. */
	static void put(ServerPlayer player, int slot, ItemStack stack) {
		AbstractContainerMenu menu = player.containerMenu;
		menu.setCarried(stack);
		menu.clicked(slot, 0, ContainerInput.PICKUP, player);
		menu.setCarried(ItemStack.EMPTY);
	}

	/** The player clicks a slot of the open menu with an empty cursor and gets what it picks up. */
	static ItemStack take(ServerPlayer player, int slot) {
		AbstractContainerMenu menu = player.containerMenu;
		menu.setCarried(ItemStack.EMPTY);
		menu.clicked(slot, 0, ContainerInput.PICKUP, player);
		ItemStack taken = menu.getCarried();
		menu.setCarried(ItemStack.EMPTY);
		return taken;
	}
}
