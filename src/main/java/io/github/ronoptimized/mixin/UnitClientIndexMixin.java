package io.github.ronoptimized.mixin;

import com.solegendary.reignofnether.unit.Relationship;
import com.solegendary.reignofnether.unit.UnitAnimationAction;
import com.solegendary.reignofnether.unit.UnitClientEvents;
import com.solegendary.reignofnether.unit.interfaces.WorkerUnit;
import io.github.ronoptimized.index.UnitIndex;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Iterator;

@Mixin(value = UnitClientEvents.class, remap = false)
public abstract class UnitClientIndexMixin {
    @Shadow @Final @Mutable private static ArrayList<LivingEntity> allUnits;

    @Inject(method = "<clinit>", at = @At("RETURN"))
    private static void ronopt$installIndex(CallbackInfo ci) {
        allUnits = new UnitIndex<>(allUnits, LivingEntity::getId);
    }

    @Redirect(method = {"syncOwnerName", "syncScenarioRoleIndex", "syncUnitStats", "syncWorkerUnit",
            "syncUnitResources", "syncAnchorPos", "removeAnchorPos", "playAttackAnimation",
            "makeVillagerVeteran", "syncUnitEatingFood"},
            at = @At(value = "INVOKE", target = "Ljava/util/ArrayList;iterator()Ljava/util/Iterator;"), require = 10)
    private static Iterator<LivingEntity> ronopt$indexedLookup(ArrayList<LivingEntity> units, int id) {
        return ((UnitIndex<LivingEntity>) units).only(id);
    }

    @Redirect(method = "playKeyframeAnimation",
            at = @At(value = "INVOKE", target = "Ljava/util/ArrayList;iterator()Ljava/util/Iterator;"))
    private static Iterator<LivingEntity> ronopt$keyframeLookup(ArrayList<LivingEntity> units, UnitAnimationAction action, int id) {
        return ((UnitIndex<LivingEntity>) units).only(id);
    }

    @Redirect(method = "syncUnitAnimation",
            at = @At(value = "INVOKE", target = "Ljava/util/ArrayList;iterator()Ljava/util/Iterator;"))
    private static Iterator<LivingEntity> ronopt$animationLookup(ArrayList<LivingEntity> units, UnitAnimationAction action, boolean start, int id) {
        return ((UnitIndex<LivingEntity>) units).only(id);
    }

    /** @author ronoptimized @reason Replace nested ID searches with the unit index. */
    @Overwrite(remap = false)
    public static void syncIdleWorkers(int[] ids) {
        if (Minecraft.getInstance().level == null) return;
        UnitClientEvents.idleWorkerIds.clear();
        for (int id : ids) {
            LivingEntity unit = ((UnitIndex<LivingEntity>) allUnits).find(id);
            if (unit instanceof WorkerUnit && UnitClientEvents.getPlayerToEntityRelationship(unit) == Relationship.OWNED)
                UnitClientEvents.idleWorkerIds.add(id);
        }
    }
}
