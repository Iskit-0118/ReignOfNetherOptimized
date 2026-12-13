package io.github.ronoptimized.mixin;

import com.solegendary.reignofnether.items.ItemClientboundPacket;
import io.github.ronoptimized.network.DeltaSync;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = ItemClientboundPacket.class, remap = false)
public abstract class InventorySyncMixin {
    @Inject(method = "syncInventory", at = @At("HEAD"))
    private static void ronopt$inventory(Entity entity, List<ItemStack> items, CallbackInfo ci) {
        DeltaSync.invalidate(entity, DeltaSync.Field.INVENTORY);
    }
}
