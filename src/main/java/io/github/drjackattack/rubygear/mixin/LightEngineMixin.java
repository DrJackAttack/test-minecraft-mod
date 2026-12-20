package io.github.drjackattack.rubygear.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.lighting.LightEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.github.drjackattack.rubygear.light.SuitLights;
import io.github.drjackattack.rubygear.light.SuitLit;

/**
 * Adds the ruby suits' light where light is read. The engine's own light data stays as it was, so the suits' light is
 * never saved with the world or sent to players.
 */
@Mixin(LightEngine.class)
public abstract class LightEngineMixin implements SuitLit {
	/** Null until a suit's light is first asked for. */
	@Unique
	private volatile SuitLights rubyGearLights;

	@Override
	public SuitLights rubyGearSuitLights() {
		SuitLights lights = rubyGearLights;

		if (lights == null) {
			lights = new SuitLights();
			rubyGearLights = lights;
		}

		return lights;
	}

	@ModifyReturnValue(method = "getLightValue", at = @At("RETURN"))
	private int rubyGearAddSuitLight(int level, BlockPos pos) {
		SuitLights lights = rubyGearLights;
		return lights == null ? level : Math.max(level, lights.levelAt(pos));
	}

	@Inject(method = "checkBlock", at = @At("TAIL"))
	private void rubyGearNoticeChange(BlockPos pos, CallbackInfo info) {
		SuitLights lights = rubyGearLights;

		if (lights != null) {
			lights.blockChanged(pos);
		}
	}
}
