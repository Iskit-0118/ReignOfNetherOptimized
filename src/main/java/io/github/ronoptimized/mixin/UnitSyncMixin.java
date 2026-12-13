package io.github.ronoptimized.mixin;

import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.packets.UnitSyncClientboundPacket;
import io.github.ronoptimized.network.DeltaSync;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = UnitSyncClientboundPacket.class, remap = false)
public abstract class UnitSyncMixin {
    @Inject(method = "sendSyncStatsPacket", at = @At("HEAD"))
    private static void ronopt$stats(List<ServerPlayer> players, LivingEntity entity, CallbackInfo ci) {
        DeltaSync.invalidate(entity, DeltaSync.Field.STATS);
    }

    @Inject(method = "sendSyncResourcesPacket", at = @At("HEAD"))
    private static void ronopt$resources(Unit unit, CallbackInfo ci) {
        DeltaSync.invalidate((LivingEntity) unit, DeltaSync.Field.RESOURCES);
    }

    @Inject(method = "sendSyncAnchorPosPacket", at = @At("HEAD"))
    private static void ronopt$anchor(LivingEntity entity, BlockPos pos, CallbackInfo ci) {
        DeltaSync.invalidate(entity, DeltaSync.Field.ANCHOR);
    }

    @Inject(method = "sendRemoveAnchorPosPacket", at = @At("HEAD"))
    private static void ronopt$removeAnchor(LivingEntity entity, CallbackInfo ci) {
        DeltaSync.invalidate(entity, DeltaSync.Field.ANCHOR);
    }

    @Inject(method = "makeVillagerVeteran", at = @At("HEAD"))
    private static void ronopt$veteran(LivingEntity entity, CallbackInfo ci) {
        DeltaSync.invalidate(entity, DeltaSync.Field.VETERAN);
    }
}
