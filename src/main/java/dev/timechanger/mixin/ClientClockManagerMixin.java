package dev.timechanger.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.ClientClockManager;
import net.minecraft.core.Holder;
import net.minecraft.world.clock.WorldClock;

import dev.timechanger.TimeChangerClient;
import dev.timechanger.TimeChangerConfig;

/**
 * In 26.2 the sun, moon, stars, sky colour, sky light and moon phase are all read from
 * timelines that sample the client's world clocks. Replacing the clock's tick count here
 * changes all of them at once, on this client only.
 */
@Mixin(ClientClockManager.class)
abstract class ClientClockManagerMixin {
	@Inject(method = "getTotalTicks", at = @At("HEAD"), cancellable = true)
	private void timechanger$overrideTotalTicks(Holder<WorldClock> clock, CallbackInfoReturnable<Long> cir) {
		if (TimeChangerClient.overridesClock(clock)) {
			cir.setReturnValue(TimeChangerConfig.get().totalTicks());
		}
	}
}
