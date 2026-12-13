package io.github.ronoptimized.index;

import com.solegendary.reignofnether.building.BuildingPlacement;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class BuildingIndex extends ArrayList<BuildingPlacement> {
    private final Long2ObjectOpenHashMap<List<BuildingPlacement>> chunks = new Long2ObjectOpenHashMap<>();
    private int indexedVersion = -1;

    public BuildingIndex(Collection<BuildingPlacement> buildings) { super(buildings); }

    public List<BuildingPlacement> candidates(BlockPos pos) {
        if (indexedVersion != modCount) {
            chunks.clear();
            for (BuildingPlacement b : this) {
                int x0 = b.minCorner.getX() >> 4, x1 = b.maxCorner.getX() >> 4;
                int z0 = b.minCorner.getZ() >> 4, z1 = b.maxCorner.getZ() >> 4;
                for (int x = x0; x <= x1; x++)
                    for (int z = z0; z <= z1; z++) addToChunk(x, z, b);
                int x = b.originPos.getX() >> 4, z = b.originPos.getZ() >> 4;
                if (x < x0 || x > x1 || z < z0 || z > z1) addToChunk(x, z, b);
            }
            indexedVersion = modCount;
        }
        List<BuildingPlacement> list = chunks.get(ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4));
        return list == null ? List.of() : list;
    }

    private void addToChunk(int x, int z, BuildingPlacement b) {
        long key = ChunkPos.asLong(x, z);
        List<BuildingPlacement> list = chunks.get(key);
        if (list == null) {
            list = new ArrayList<>();
            chunks.put(key, list);
        }
        list.add(b);
    }

    @Override public void clear() {
        super.clear();
        chunks.clear();
        indexedVersion = modCount;
    }
}
