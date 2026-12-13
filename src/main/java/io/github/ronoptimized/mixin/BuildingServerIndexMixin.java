package io.github.ronoptimized.mixin;

import com.solegendary.reignofnether.building.BuildingServerEvents;
import com.solegendary.reignofnether.building.BuildingPlacement;
import io.github.ronoptimized.index.BuildingIndex;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;

@Mixin(value = BuildingServerEvents.class, remap = false)
public abstract class BuildingServerIndexMixin {
    @Shadow @Final @Mutable private static ArrayList<BuildingPlacement> buildings;

    @Inject(method = "<clinit>", at = @At("RETURN"))
    private static void ronopt$installIndex(CallbackInfo ci) {
        buildings = new BuildingIndex(buildings);
    }
}
