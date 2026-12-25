package com.sumirelabs.pepesmending.mixin.mystcraft;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.sumirelabs.pepesmending.mystcraft.NoBlocks;
import com.xcompwiz.mystcraft.instability.InstabilityBlockManager;
import com.xcompwiz.mystcraft.world.profiling.ChunkProfiler;

/**
 * Keeps the server from pausing for about 0.2 s at its start and while someone explores an age.
 * <p>
 * To rate the blocks of an age, Mystcraft looked up every kind of block six times for each of the 65536 positions in a
 * chunk. This looks them up once and adds up the same numbers in the same order.
 */
@Mixin(value = ChunkProfiler.class, remap = false)
public abstract class ChunkProfilerMixin {

    @Shadow private Map<String, ChunkProfiler.ChunkProfileData> blockmaps;
    @Shadow private float[] accessibility;

    /** Leaves out Mystcraft's own sum. */
    @WrapOperation(
        method = "calculateSplitInstability",
        at = @At(
            value = "INVOKE",
            target = "Lcom/xcompwiz/mystcraft/instability/InstabilityBlockManager;getWatchedBlocks()Ljava/util/Collection;"))
    private Collection<String> pepesmending$sumLater(Operation<Collection<String>> original) {
        return Collections.emptyList();
    }

    @Inject(
        method = "calculateSplitInstability",
        at = @At(
            value = "FIELD",
            target = "Lcom/xcompwiz/mystcraft/world/profiling/ChunkProfiler;lastsplitcalc:Ljava/util/HashMap;",
            opcode = Opcodes.PUTFIELD))
    private void pepesmending$sum(CallbackInfoReturnable<HashMap<String, Float>> cir,
        @Local HashMap<String, Float> split) {
        for (String block : InstabilityBlockManager.getWatchedBlocks()) {
            ChunkProfiler.ChunkProfileData found = blockmaps.get(block);
            if (found.count < 100) continue;
            float sum = 0;
            if (found.data != NoBlocks.COUNTS) {
                float factor1 = InstabilityBlockManager.ro_factor1s.get(block);
                float factor2 = InstabilityBlockManager.ro_factor2s.get(block);
                for (int i = 0; i < NoBlocks.COUNTS.length; i++) {
                    float average = (float) found.data[i] / found.count;
                    sum += average * accessibility[i >> 8] * factor1 + average * factor2;
                }
            }
            split.put(block, sum);
        }
    }

    /** This method reads the counts only to raise them. */
    @WrapOperation(
        method = "profileChunk",
        at = @At(
            value = "FIELD",
            target = "Lcom/xcompwiz/mystcraft/world/profiling/ChunkProfiler$ChunkProfileData;data:[I",
            opcode = Opcodes.GETFIELD),
        require = 2)
    private int[] pepesmending$ownCounts(ChunkProfiler.ChunkProfileData blocks, Operation<int[]> original) {
        if (blocks.data == NoBlocks.COUNTS) blocks.data = new int[NoBlocks.COUNTS.length];
        return original.call(blocks);
    }

}
