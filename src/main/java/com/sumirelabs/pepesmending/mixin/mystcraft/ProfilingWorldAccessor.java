package com.sumirelabs.pepesmending.mixin.mystcraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.xcompwiz.mystcraft.world.profiling.WorldProviderMystDummy;

@Mixin(value = WorldProviderMystDummy.class, remap = false)
public interface ProfilingWorldAccessor {

    /** The row of chunks that is being generated. The next ones follow towards positive x. */
    @Accessor("chunkX")
    int pepesmending$getRow();

    /** Everything before this row is an empty chunk. */
    @Accessor("chunkX_min")
    static int pepesmending$getFirstRow() {
        throw new AssertionError();
    }

    @Accessor("chunkX_min")
    static void pepesmending$setFirstRow(int row) {
        throw new AssertionError();
    }

}
