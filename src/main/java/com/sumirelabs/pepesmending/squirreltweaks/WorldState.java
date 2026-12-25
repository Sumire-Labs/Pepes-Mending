package com.sumirelabs.pepesmending.squirreltweaks;

import java.lang.ref.WeakReference;

import net.minecraft.world.World;

/** A world and what a mod stores for it. Can be shared between threads, and keeps neither of them in memory. */
public final class WorldState extends WeakReference<World> {

    private final WeakReference<Object> state;

    public WorldState(World world, Object state) {
        super(world);
        this.state = new WeakReference<>(state);
    }

    /** @return null if this belongs to another world */
    public Object of(World world) {
        return get() == world ? state.get() : null;
    }

}
