package com.sumirelabs.pepesmending.minecraft;

import java.util.function.Predicate;

import com.sumirelabs.pepesmending.mixin.minecraft.BlockStateContainerAccessor;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.world.chunk.BlockStatePaletteHashMap;
import net.minecraft.world.chunk.BlockStatePaletteLinear;
import net.minecraft.world.chunk.IBlockStatePalette;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

/** Finds out quickly which blocks are not in a part of a chunk. Only for the client. */
public final class SectionBlocks {

    private SectionBlocks() {}

    /**
     * Each 16 blocks high part of a chunk has a list of the blocks in it, the palette. It can still name blocks that
     * are gone, but never lacks one.
     */
    public static boolean mayContain(ExtendedBlockStorage section, Predicate<Block> blocks) {
        IBlockStatePalette palette = ((BlockStateContainerAccessor) section.getData()).pepesmending$getPalette();
        int size = getMaxSize(palette);
        if (size == 0) return true;
        for (int i = 0; i < size; i++) {
            IBlockState state = palette.getBlockState(i);
            if (state != null && blocks.test(state.getBlock())) return true;
        }
        return false;
    }

    /** @return 0 if it is not a list, as in parts with more than 256 different blocks */
    private static int getMaxSize(IBlockStatePalette palette) {
        if (palette instanceof BlockStatePaletteLinear) return 1 << 4;
        if (palette instanceof BlockStatePaletteHashMap) return 1 << 8;
        return 0;
    }

}
