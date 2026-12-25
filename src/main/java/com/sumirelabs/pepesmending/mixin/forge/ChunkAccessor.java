package com.sumirelabs.pepesmending.mixin.forge;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.Chunk;

@Mixin(Chunk.class)
public interface ChunkAccessor {

    /** The chunk that is being filled with trees, ores and structures, or null. Added by Forge. */
    @Accessor(value = "populating", remap = false)
    static ChunkPos pepesmending$getPopulating() {
        throw new AssertionError();
    }

}
