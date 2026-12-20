package io.github.drjackattack.rubygear.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;

import io.github.drjackattack.rubygear.light.SuitLights;

/**
 * Keeps blocks from reacting to a ruby suit's light. A glowstone's light melts ice and grows plants; a suit that did so
 * would leave changes behind wherever its wearer had been.
 */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseMixin {
	@WrapMethod(method = "randomTick")
	private void rubyGearTickWithoutSuits(ServerLevel level, BlockPos pos, RandomSource random,
			Operation<Void> original) {
		SuitLights.withoutSuits(() -> original.call(level, pos, random));
	}

	@WrapMethod(method = "canSurvive")
	private boolean rubyGearSurviveWithoutSuits(LevelReader level, BlockPos pos, Operation<Boolean> original) {
		return SuitLights.withoutSuits(() -> original.call(level, pos));
	}
}
