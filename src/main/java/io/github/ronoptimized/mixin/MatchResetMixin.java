package io.github.ronoptimized.mixin;

import com.solegendary.reignofnether.player.PlayerServerEvents;
import io.github.ronoptimized.network.DeltaSync;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PlayerServerEvents.class, remap = false)
public abstract class MatchResetMixin {
    @Inject(method = "resetRTS", at = @At("RETURN"))
    private static void ronopt$resetDelta(boolean hardReset, CallbackInfoReturnable<Integer> cir) { DeltaSync.clear(); }
}
