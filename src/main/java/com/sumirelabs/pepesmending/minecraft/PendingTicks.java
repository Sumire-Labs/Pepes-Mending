package com.sumirelabs.pepesmending.minecraft;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.NextTickListEntry;
import net.minecraft.world.gen.structure.StructureBoundingBox;

/** The scheduled block ticks of a world, which also knows the ones of each chunk. */
public final class PendingTicks extends TreeSet<NextTickListEntry> {

    private final Long2ObjectMap<Set<NextTickListEntry>> byChunk = new Long2ObjectOpenHashMap<>();
    /** The number of ticks in {@link #byChunk}. It is wrong if something changed the set in a way that isn't covered. */
    private int indexed;

    /** The ticks in this box, in the order of the whole set. */
    public Iterator<NextTickListEntry> iterator(StructureBoundingBox box) {
        int minX = box.minX >> 4;
        int maxX = box.maxX - 1 >> 4;
        int minZ = box.minZ >> 4;
        int maxZ = box.maxZ - 1 >> 4;
        if (indexed != size()) rebuild();
        if ((maxX - minX + 1L) * (maxZ - minZ + 1L) > byChunk.size()) return iterator();

        List<NextTickListEntry> found = new ArrayList<>();
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                Set<NextTickListEntry> ticks = byChunk.get(ChunkPos.asLong(x, z));
                if (ticks == null) continue;
                for (NextTickListEntry tick : ticks) {
                    BlockPos pos = tick.position;
                    if (pos.getX() >= box.minX && pos.getX() < box.maxX && pos.getZ() >= box.minZ
                        && pos.getZ() < box.maxZ) found.add(tick);
                }
            }
        }
        found.sort(null);
        return new Removing(found.iterator(), false);
    }

    @Override
    public Iterator<NextTickListEntry> iterator() {
        return new Removing(super.iterator(), true);
    }

    @Override
    public boolean add(NextTickListEntry tick) {
        if (!super.add(tick)) return false;
        index(tick);
        return true;
    }

    @Override
    public boolean remove(Object tick) {
        if (!super.remove(tick)) return false;
        unindex((NextTickListEntry) tick);
        return true;
    }

    @Override
    public void clear() {
        super.clear();
        byChunk.clear();
        indexed = 0;
    }

    private void rebuild() {
        byChunk.clear();
        indexed = 0;
        for (NextTickListEntry tick : this) index(tick);
    }

    private void index(NextTickListEntry tick) {
        long chunk = chunkOf(tick);
        Set<NextTickListEntry> ticks = byChunk.get(chunk);
        if (ticks == null) byChunk.put(chunk, ticks = new ReferenceOpenHashSet<>());
        if (ticks.add(tick)) indexed++;
    }

    private void unindex(NextTickListEntry tick) {
        long chunk = chunkOf(tick);
        Set<NextTickListEntry> ticks = byChunk.get(chunk);
        if (ticks == null || !ticks.remove(tick)) return;
        indexed--;
        if (ticks.isEmpty()) byChunk.remove(chunk);
    }

    private static long chunkOf(NextTickListEntry tick) {
        return ChunkPos.asLong(tick.position.getX() >> 4, tick.position.getZ() >> 4);
    }

    private final class Removing implements Iterator<NextTickListEntry> {

        private final Iterator<NextTickListEntry> ticks;
        private final boolean overTheSet;
        private NextTickListEntry last;

        private Removing(Iterator<NextTickListEntry> ticks, boolean overTheSet) {
            this.ticks = ticks;
            this.overTheSet = overTheSet;
        }

        @Override
        public boolean hasNext() {
            return ticks.hasNext();
        }

        @Override
        public NextTickListEntry next() {
            return last = ticks.next();
        }

        @Override
        public void remove() {
            if (overTheSet) {
                ticks.remove();
                unindex(last);
            } else {
                PendingTicks.this.remove(last);
            }
        }

    }

}
