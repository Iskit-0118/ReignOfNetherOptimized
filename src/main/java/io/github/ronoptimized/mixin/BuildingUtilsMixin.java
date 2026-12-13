package io.github.ronoptimized.mixin;

import com.solegendary.reignofnether.building.BuildingPlacement;
import com.solegendary.reignofnether.building.BuildingUtils;
import io.github.ronoptimized.index.BuildingIndex;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Mixin(value = BuildingUtils.class, remap = false)
public abstract class BuildingUtilsMixin {
    @Redirect(method = {"findBuilding", "isPosInsideAnyBuilding", "isPosInsideFarm"},
            at = @At(value = "INVOKE", target = "Lcom/solegendary/reignofnether/building/BuildingUtils;getBuildingsList(Z)Ljava/util/List;"), require = 3)
    private static List<BuildingPlacement> ronopt$localBuildings(boolean client, boolean side, BlockPos pos) {
        return ((BuildingIndex) BuildingUtils.getBuildingsList(client)).candidates(pos);
    }
}
