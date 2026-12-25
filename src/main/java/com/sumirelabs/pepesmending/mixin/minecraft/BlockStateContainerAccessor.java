package com.sumirelabs.pepesmending.mixin.minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.sumirelabs.pepesmending.riftlib.AnimatedBlocks;

import net.minecraft.world.chunk.BlockStateContainer;
import net.minecraft.world.chunk.IBlockStatePalette;

/** Lets {@link AnimatedBlocks} see which blocks a part of a chunk can contain. */
@Mixin(BlockStateContainer.class)
public interface BlockStateContainerAccessor {

    @Accessor("palette")
    IBlockStatePalette pepesmending$getPalette();

}
