package io.github.ronoptimized.network;

import com.solegendary.reignofnether.building.BuildingPlacement;
import com.solegendary.reignofnether.fogofwar.FogOfWarServerEvents;
import com.solegendary.reignofnether.items.ItemClientboundPacket;
import com.solegendary.reignofnether.registrars.PacketHandler;
import com.solegendary.reignofnether.resources.ResourceName;
import com.solegendary.reignofnether.resources.Resources;
import com.solegendary.reignofnether.unit.UnitSyncAction;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.interfaces.WorkerUnit;
import com.solegendary.reignofnether.unit.packets.UnitSyncClientboundPacket;
import com.solegendary.reignofnether.unit.packets.UnitSyncWorkerClientBoundPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = "ronoptimized")
public final class DeltaSync {
    public enum Field { STATS, RESOURCES, ANCHOR, VETERAN, WORKER, INVENTORY }
    private static int syncRounds;
    private static final int FIELD_COUNT = Field.values().length;
    private static final IdentityHashMap<ServerPlayer, IdentityHashMap<Entity, Object[]>> sent = new IdentityHashMap<>();

    private record Stats(float health, float absorb, double x, double y, double z, int pop, String owner) {}
    private record Cargo(int food, int wood, int ore, int emerald) {}
    private record Work(boolean building, boolean gathering, ResourceName resource, BlockPos target, int ticks, BlockPos farm) {}

    private static List<ServerPlayer> players(Entity entity) {
        return entity.getServer().getPlayerList().getPlayers();
    }

    // The original packet types and visibility rules are retained. Null visibility means an original broadcast.
    private static void send(Entity entity, List<ServerPlayer> players, Field field, Object value,
                             BlockPos visibility, boolean refresh, Supplier<?> packet) {
        ArrayList<ServerPlayer> recipients = null;
        int slot = field.ordinal();
        for (ServerPlayer player : players) {
            var units = sent.computeIfAbsent(player, p -> new IdentityHashMap<>());
            if (visibility != null && !FogOfWarServerEvents.isBlockVisibleFor(player, visibility.getX(), visibility.getZ())) {
                Object[] previous = units.get(entity);
                if (previous != null) previous[slot] = null;
                continue;
            }
            Object[] previous = units.computeIfAbsent(entity, e -> new Object[FIELD_COUNT]);
            if (!refresh && value.equals(previous[slot])) continue;
            previous[slot] = value;
            if (recipients == null) recipients = new ArrayList<>();
            recipients.add(player);
        }
        if (recipients == null) return;
        Object message = packet.get();
        if (visibility == null && recipients.size() == players.size()) {
            PacketHandler.INSTANCE.send(PacketDistributor.ALL.noArg(), message);
        } else {
            for (ServerPlayer player : recipients)
                PacketHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), message);
        }
    }

    public static void stats(List<ServerPlayer> players, LivingEntity entity) {
        String owner = "";
        int pop = 0;
        if (entity instanceof Unit unit) {
            owner = unit.getOwnerName();
            CompoundTag tag = entity.getPersistentData();
            pop = tag.contains("popCost", Tag.TAG_INT) ? tag.getInt("popCost") : unit.getCost().population;
        }
        Stats s = new Stats(entity.getHealth(), entity.getAbsorptionAmount(), entity.getX(), entity.getY(), entity.getZ(), pop, owner);
        send(entity, players, Field.STATS, s, entity.getOnPos(), false,
                () -> new UnitSyncClientboundPacket(UnitSyncAction.SYNC_STATS, entity.getId(), 0,
                        s.health, s.absorb, s.x, s.y, s.z, 0, 0, 0, 0, s.pop, s.owner));
    }

    public static void resources(Unit unit) {
        LivingEntity entity = (LivingEntity) unit;
        Resources r = Resources.getTotalResourcesFromItems(unit.getItems());
        Cargo s = new Cargo(r.food, r.wood, r.ore, r.emerald);
        send(entity, players(entity), Field.RESOURCES, s, null, false,
                () -> new UnitSyncClientboundPacket(UnitSyncAction.SYNC_RESOURCES, entity.getId(), 0,
                        0, 0, 0, 0, 0, s.food, s.wood, s.ore, s.emerald, 0, ""));
    }

    public static void anchor(LivingEntity entity, BlockPos pos) {
        BlockPos s = pos.immutable();
        send(entity, players(entity), Field.ANCHOR, s, null, false,
                () -> new UnitSyncClientboundPacket(UnitSyncAction.SYNC_ANCHOR_POS, entity.getId(), 0,
                        0, 0, s.getX(), s.getY(), s.getZ(), 0, 0, 0, 0, 0, ""));
    }

    public static void veteran(LivingEntity entity) {
        send(entity, players(entity), Field.VETERAN, Boolean.TRUE, null, false,
                () -> new UnitSyncClientboundPacket(UnitSyncAction.MAKE_VILLAGER_VETERAN, entity.getId(), 0,
                        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, ""));
    }

    public static void worker(LivingEntity entity) {
        if (!(entity instanceof WorkerUnit unit)) return;
        var goal = unit.getGatherResourceGoal();
        BlockPos target = goal.getGatherTarget();
        BuildingPlacement farm = goal.getTargetFarm();
        Work s = new Work(unit.getBuildRepairGoal().isBuilding(), goal.isGathering(), goal.getTargetResourceName(),
                target == null ? BlockPos.ZERO : target.immutable(), goal.getGatherTicksLeft(),
                farm == null ? BlockPos.ZERO : farm.originPos.immutable());
        // Active gathering uses a client-side countdown; keep its original periodic corrections.
        boolean refresh = s.building || s.gathering || target != null || farm != null;
        send(entity, players(entity), Field.WORKER, s, visibleAt(entity), refresh,
                () -> new UnitSyncWorkerClientBoundPacket(entity.getId(), s.building, s.gathering, s.resource, s.target, s.ticks, s.farm));
    }

    public static void inventory(Entity entity, List<ItemStack> items) {
        List<CompoundTag> s = items.stream().map(item -> item.save(new CompoundTag())).toList();
        send(entity, players(entity), Field.INVENTORY, s, visibleAt(entity), false,
                () -> new ItemClientboundPacket(entity.getId(), items));
    }

    private static BlockPos visibleAt(Entity entity) {
        return FogOfWarServerEvents.isEnabled() ? entity.blockPosition() : null;
    }

    // Explicit sends remain authoritative; invalidate only their corresponding periodic cache.
    public static void invalidate(Entity entity, Field field) {
        for (var units : sent.values()) {
            Object[] previous = units.get(entity);
            if (previous != null) previous[field.ordinal()] = null;
        }
    }

    private static void forget(ServerPlayer player, Entity entity) {
        var units = sent.get(player);
        if (units != null) units.remove(entity);
    }

    @SubscribeEvent public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer player) forget(player, event.getTarget());
    }

    @SubscribeEvent public static void stopTracking(PlayerEvent.StopTracking event) {
        if (event.getEntity() instanceof ServerPlayer player) forget(player, event.getTarget());
    }

    @SubscribeEvent public static void leave(EntityLeaveLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof Unit)
            for (var units : sent.values()) units.remove(event.getEntity());
    }

    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) sent.remove(player);
    }

    @SubscribeEvent public static void clonePlayer(PlayerEvent.Clone event) {
        if (event.getOriginal() instanceof ServerPlayer player) sent.remove(player);
    }

    @SubscribeEvent public static void changeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) sent.remove(player);
    }

    @SubscribeEvent public static void stop(ServerStoppedEvent event) { clear(); }

    // Retain occasional authoritative correction of client-side state.
    public static void beginRound() {
        if (++syncRounds == 5) clear();
    }

    public static void clear() { sent.clear(); syncRounds = 0; }
}
