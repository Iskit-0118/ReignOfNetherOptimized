package io.github.ronoptimized.mixin;

import com.solegendary.reignofnether.minimap.MinimapClientEvents;
import com.solegendary.reignofnether.unit.VirtualUnit;
import io.github.ronoptimized.index.UnitIndex;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Iterator;

@Mixin(value = MinimapClientEvents.class, remap = false)
public abstract class VirtualUnitIndexMixin {
    @Shadow @Final @Mutable public static ArrayList<VirtualUnit> virtualUnits;

    @Inject(method = "<clinit>", at = @At("RETURN"))
    private static void ronopt$installIndex(CallbackInfo ci) {
        virtualUnits = new UnitIndex<>(virtualUnits, unit -> unit.id);
    }

    @Redirect(method = "syncVirtualUnits",
            at = @At(value = "INVOKE", target = "Ljava/util/ArrayList;iterator()Ljava/util/Iterator;"))
    private static Iterator<VirtualUnit> ronopt$virtualLookup(ArrayList<VirtualUnit> units, BlockPos pos, int id) {
        return ((UnitIndex<VirtualUnit>) units).only(id);
    }
}
