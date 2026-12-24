package com.sumirelabs.pepesmending.mixin.betternether;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import paulevs.betternether.blocks.BlockInventoryUniversal;

/** Drops the items in a Chest of Drawers when it is broken. BetterNether deletes them. */
@Mixin(BlockInventoryUniversal.class)
public abstract class BlockInventoryUniversalMixin extends BlockContainer {

    protected BlockInventoryUniversalMixin(Material material) {
        super(material);
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        if (world.getTileEntity(pos) instanceof IInventory drawers) {
            InventoryHelper.dropInventoryItems(world, pos, drawers);
            world.updateComparatorOutputLevel(pos, this);
        }
        super.breakBlock(world, pos, state);
    }

}
