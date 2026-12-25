package com.sumirelabs.pepesmending.mixin.mekanism;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.sumirelabs.pepesmending.mekanism.LastSight;

import mekanism.common.tile.transmitter.TileEntityTransmitter;

/** Keeps what {@link RenderTransmitterBaseMixin} found out. */
@Mixin(value = TileEntityTransmitter.class, remap = false)
public abstract class TileEntityTransmitterMixin implements LastSight {

    @Unique private static final long pepesmending$KEPT_NANOS = 100_000_000;

    @Unique private Boolean pepesmending$inSight;
    @Unique private long pepesmending$checkedAt;

    @Override
    public Boolean pepesmending$getLastSight() {
        boolean recent = System.nanoTime() - pepesmending$checkedAt < pepesmending$KEPT_NANOS;
        return recent ? pepesmending$inSight : null;
    }

    @Override
    public void pepesmending$setLastSight(boolean inSight) {
        pepesmending$inSight = inSight;
        pepesmending$checkedAt = System.nanoTime();
    }

}
