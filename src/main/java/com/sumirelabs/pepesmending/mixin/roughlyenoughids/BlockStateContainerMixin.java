package com.sumirelabs.pepesmending.mixin.roughlyenoughids;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.Arrays;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BitArray;
import net.minecraft.world.chunk.BlockStateContainer;
import net.minecraft.world.chunk.IBlockStatePalette;
import net.minecraft.world.chunk.NibbleArray;

/**
 * Makes saving chunks faster with RoughlyEnoughIDs, which looked up the state of each of the 4096 blocks of a section in
 * a hash map. This looks up each kind of block once and writes the same bytes. The priority makes it run first.
 */
@Mixin(value = BlockStateContainer.class, priority = 500)
public abstract class BlockStateContainerMixin {

    @Shadow
    @Final
    protected static IBlockState AIR_BLOCK_STATE;

    @Unique
    private static final MethodHandle pepesmending$SET_PALETTE = pepesmending$findSetter();

    @Shadow
    protected BitArray storage;
    @Shadow
    protected IBlockStatePalette palette;
    @Shadow
    private int bits;

    @Inject(method = "getDataForNBT", at = @At("HEAD"), cancellable = true)
    private void pepesmending$writeSection(byte[] blockIds, NibbleArray data, CallbackInfoReturnable<NibbleArray> cir)
        throws Throwable {
        // With more than 8 bits there is no palette. RoughlyEnoughIDs handles that.
        if (pepesmending$SET_PALETTE == null || bits > 8 || (Object) getClass() != BlockStateContainer.class) return;

        int kinds = 1 << bits;
        int[] newIds = new int[kinds]; // By the number in our palette. Zero means not seen yet, so all are one higher.
        IBlockState[] states = new IBlockState[kinds];
        int[] newPalette = new int[kinds];
        int count = 0;
        byte[] nibbles = data.getData();
        long[] longs = storage.getBackingLongArray();
        for (int i = 0, bit = 0; i < 4096; i++, bit += bits) {
            long value = longs[bit >> 6] >>> bit;
            if ((bit & 63) + bits > 64) value |= longs[(bit >> 6) + 1] << -bit;
            int oldId = (int) value & kinds - 1;
            int id = newIds[oldId] - 1;
            if (id < 0) {
                IBlockState state = palette.getBlockState(oldId);
                if (state == null) state = AIR_BLOCK_STATE;
                id = 0;
                while (id < count && states[id] != state) id++;
                if (id == count) {
                    states[count] = state;
                    newPalette[count++] = Block.BLOCK_STATE_IDS.get(state);
                }
                newIds[oldId] = id + 1;
            }
            blockIds[i] = (byte) (id >> 4);
            nibbles[i >> 1] = (byte) ((i & 1) == 0 ? id & 15 : nibbles[i >> 1] | id << 4);
        }
        pepesmending$SET_PALETTE.invoke((Object) this, Arrays.copyOf(newPalette, count));
        cir.setReturnValue(null);
    }

    @Unique
    private static MethodHandle pepesmending$findSetter() {
        try {
            return MethodHandles.publicLookup()
                .findVirtual(
                    Class.forName("org.dimdev.jeid.ducks.INewBlockStateContainer"),
                    "setTemporaryPalette",
                    MethodType.methodType(void.class, int[].class));
        } catch (ReflectiveOperationException e) {
            return null; // Another version, so leave it to RoughlyEnoughIDs.
        }
    }

}
