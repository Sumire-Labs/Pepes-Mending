package com.sumirelabs.pepesmending.mixin.thaumicaugmentation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.sumirelabs.pepesmending.thaumicaugmentation.WardedChunk;

import net.minecraft.world.chunk.Chunk;

/** Keeps what {@link WardEventHandlerMixin} looks up. */
@Mixin(Chunk.class)
public abstract class ChunkMixin implements WardedChunk {

    @Unique private Object pepesmending$wards;

    @Override
    public Object pepesmending$getWards() {
        return pepesmending$wards;
    }

    @Override
    public void pepesmending$setWards(Object wards) {
        pepesmending$wards = wards;
    }

}
