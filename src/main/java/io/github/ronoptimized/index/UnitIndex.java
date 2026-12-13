package io.github.ronoptimized.index;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

public final class UnitIndex<T> extends ArrayList<T> {
    private final Int2ObjectOpenHashMap<T> byId = new Int2ObjectOpenHashMap<>();
    private final ToIntFunction<T> id;

    public UnitIndex(Collection<T> units, ToIntFunction<T> id) {
        super(units);
        this.id = id;
        for (T unit : units) byId.put(id.applyAsInt(unit), unit);
    }

    public T find(int entityId) { return byId.get(entityId); }

    public Iterator<T> only(int entityId) {
        T unit = find(entityId);
        return unit == null ? Collections.emptyIterator() : Collections.singleton(unit).iterator();
    }

    @Override public boolean add(T unit) {
        byId.put(id.applyAsInt(unit), unit);
        return super.add(unit);
    }

    @Override public boolean removeIf(Predicate<? super T> filter) {
        return super.removeIf(unit -> {
            if (!filter.test(unit)) return false;
            byId.remove(id.applyAsInt(unit));
            return true;
        });
    }

    @Override public void clear() {
        super.clear();
        byId.clear();
    }
}
