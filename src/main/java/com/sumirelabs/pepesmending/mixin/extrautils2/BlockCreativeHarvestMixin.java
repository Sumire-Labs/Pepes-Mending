package com.sumirelabs.pepesmending.mixin.extrautils2;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;

import com.rwtema.extrautils2.blocks.BlockCreativeHarvest;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Fixes an error when breaking a Creative Harvest block. It drops what the block it imitates drops, but without one it
 * imitates itself and calls itself until the stack overflows.
 */
@Mixin(BlockCreativeHarvest.class)
public abstract class BlockCreativeHarvestMixin {

    @WrapWithCondition(
        method = "harvestBlock",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/Block;harvestBlock(Lnet/minecraft/world/World;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/tileentity/TileEntity;Lnet/minecraft/item/ItemStack;)V"))
    private boolean pepesmending$imitateOthersOnly(Block imitated, World world, EntityPlayer player, BlockPos pos,
        IBlockState state, TileEntity tile, ItemStack tool) {
        return imitated != (Object) this;
    }

}
