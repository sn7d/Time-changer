package dev.timechanger.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.level.Level;

import dev.timechanger.TimeChangerClient;
import dev.timechanger.WeatherMode;

/** Replaces the rain and thunder levels of the client's world (never the server's). */
@Mixin(Level.class)
abstract class LevelWeatherMixin {
	@Inject(method = "getRainLevel", at = @At("HEAD"), cancellable = true)
	private void timechanger$overrideRain(float partialTick, CallbackInfoReturnable<Float> cir) {
		WeatherMode mode = TimeChangerClient.weatherOverride((Level) (Object) this);
		if (mode != null) {
			cir.setReturnValue(mode.rainLevel());
		}
	}

	@Inject(method = "getThunderLevel", at = @At("HEAD"), cancellable = true)
	private void timechanger$overrideThunder(float partialTick, CallbackInfoReturnable<Float> cir) {
		WeatherMode mode = TimeChangerClient.weatherOverride((Level) (Object) this);
		if (mode != null) {
			cir.setReturnValue(mode.thunderLevel());
		}
	}
}
