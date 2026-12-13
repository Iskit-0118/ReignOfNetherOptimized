package io.github.ronoptimized.mixin;

import com.solegendary.reignofnether.unit.packets.UnitSyncWorkerClientBoundPacket;
import io.github.ronoptimized.network.DeltaSync;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = UnitSyncWorkerClientBoundPacket.class, remap = false)
public abstract class WorkerSyncMixin {
    @Inject(method = "sendSyncWorkerPacket", at = @At("HEAD"))
    private static void ronopt$worker(LivingEntity entity, CallbackInfo ci) {
        DeltaSync.invalidate(entity, DeltaSync.Field.WORKER);
    }
}
