package com.sumirelabs.pepesmending.mixin.minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.sumirelabs.pepesmending.minecraft.SectionBlocks;

import net.minecraft.world.chunk.BlockStateContainer;
import net.minecraft.world.chunk.IBlockStatePalette;

/** Lets {@link SectionBlocks} see which blocks a part of a chunk can contain. */
@Mixin(BlockStateContainer.class)
public interface BlockStateContainerAccessor {

    @Accessor("palette")
    IBlockStatePalette pepesmending$getPalette();

}
