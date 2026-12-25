package com.sumirelabs.pepesmending.mixin.mystcraft;

import java.util.Arrays;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.sumirelabs.pepesmending.mystcraft.NoBlocks;
import com.xcompwiz.mystcraft.world.profiling.ChunkProfiler;

/**
 * Frees over 40 MB on servers and in single player, and again for every loaded age.
 * <p>
 * Mystcraft counts how often about 180 kinds of blocks occur at each position in a chunk. Most of them never do, but
 * each had its own 256 KB of zeros. They share one now until {@link ChunkProfilerMixin} finds the first block.
 */
@Mixin(value = ChunkProfiler.ChunkProfileData.class, remap = false)
public abstract class ChunkProfileDataMixin {

    @Shadow public int[] data;

    @Inject(method = { "<init>", "readFromNBT" }, at = @At("RETURN"))
    private void pepesmending$shareZeros(CallbackInfo ci) {
        if (Arrays.equals(data, NoBlocks.COUNTS)) data = NoBlocks.COUNTS;
    }

}
