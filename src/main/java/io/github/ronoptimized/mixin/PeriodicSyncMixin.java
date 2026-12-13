package io.github.ronoptimized.mixin;

import com.solegendary.reignofnether.unit.UnitServerEvents;
import com.solegendary.reignofnether.unit.packets.UnitIdleWorkerClientBoundPacket;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import io.github.ronoptimized.network.DeltaSync;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Mixin(value = UnitServerEvents.class, remap = false)
public abstract class PeriodicSyncMixin {
    @Redirect(method = "onWorldTick", at = @At(value = "INVOKE", target = "Lcom/solegendary/reignofnether/unit/packets/UnitIdleWorkerClientBoundPacket;sendIdleWorkerPacket()V"))
    private static void ronopt$beginRound() {
        DeltaSync.beginRound();
        UnitIdleWorkerClientBoundPacket.sendIdleWorkerPacket();
    }
    @Redirect(method = "onWorldTick", at = @At(value = "INVOKE", target = "Lcom/solegendary/reignofnether/unit/packets/UnitSyncClientboundPacket;sendSyncStatsPacket(Ljava/util/List;Lnet/minecraft/world/entity/LivingEntity;)V"))
    private static void ronopt$stats(List<ServerPlayer> players, LivingEntity entity) { DeltaSync.stats(players, entity); }

    @Redirect(method = "onWorldTick", at = @At(value = "INVOKE", target = "Lcom/solegendary/reignofnether/unit/packets/UnitSyncClientboundPacket;sendSyncResourcesPacket(Lcom/solegendary/reignofnether/unit/interfaces/Unit;)V"))
    private static void ronopt$resources(Unit unit) { DeltaSync.resources(unit); }

    @Redirect(method = "onWorldTick", at = @At(value = "INVOKE", target = "Lcom/solegendary/reignofnether/unit/packets/UnitSyncClientboundPacket;sendSyncAnchorPosPacket(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/core/BlockPos;)V"))
    private static void ronopt$anchor(LivingEntity entity, BlockPos pos) { DeltaSync.anchor(entity, pos); }

    @Redirect(method = "onWorldTick", at = @At(value = "INVOKE", target = "Lcom/solegendary/reignofnether/unit/packets/UnitSyncClientboundPacket;sendRemoveAnchorPosPacket(Lnet/minecraft/world/entity/LivingEntity;)V"))
    private static void ronopt$removeAnchor(LivingEntity entity) { DeltaSync.anchor(entity, BlockPos.ZERO); }

    @Redirect(method = "onWorldTick", at = @At(value = "INVOKE", target = "Lcom/solegendary/reignofnether/unit/packets/UnitSyncClientboundPacket;makeVillagerVeteran(Lnet/minecraft/world/entity/LivingEntity;)V"))
    private static void ronopt$veteran(LivingEntity entity) { DeltaSync.veteran(entity); }

    @Redirect(method = "onWorldTick", at = @At(value = "INVOKE", target = "Lcom/solegendary/reignofnether/unit/packets/UnitSyncWorkerClientBoundPacket;sendSyncWorkerPacket(Lnet/minecraft/world/entity/LivingEntity;)V"))
    private static void ronopt$worker(LivingEntity entity) { DeltaSync.worker(entity); }

    @Redirect(method = "onWorldTick", at = @At(value = "INVOKE", target = "Lcom/solegendary/reignofnether/items/ItemClientboundPacket;syncInventory(Lnet/minecraft/world/entity/Entity;Ljava/util/List;)V"))
    private static void ronopt$inventory(Entity entity, List<ItemStack> items) { DeltaSync.inventory(entity, items); }
}
