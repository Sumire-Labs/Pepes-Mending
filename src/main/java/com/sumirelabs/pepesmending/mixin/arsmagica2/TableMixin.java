package com.sumirelabs.pepesmending.mixin.arsmagica2;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;

import am2.common.blocks.BlockInscriptionTable;
import am2.common.blocks.BlockMagiciansWorkbench;

/**
 * Restores sides of the Magician's Workbench and the Inscription Table that vanish next to other blocks. Their models
 * name the wrong neighbor for some sides: a block to the west hides the north and south side of the workbench. Neither
 * block fills its space, so drawing all sides costs next to nothing.
 */
@Mixin(value = { BlockMagiciansWorkbench.class, BlockInscriptionTable.class })
public abstract class TableMixin extends Block {

    private TableMixin(Material material) {
        super(material);
    }

    @Override
    public boolean shouldSideBeRendered(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return true;
    }

}
