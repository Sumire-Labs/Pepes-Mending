package com.sumirelabs.pepesmending.mixin.randomthings;

import java.util.Random;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sumirelabs.pepesmending.mekanism.ExtraTickable;

import lumien.randomthings.entitys.EntityTimeAccelerator;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Fixes two problems of the Time in a Bottle.
 * <p>
 * Mekanism's machines only tick once per game tick otherwise, so it can't speed them up.
 * <p>
 * It also gives the block random ticks on the player's side, where blocks never get any. Some aren't prepared for that:
 * using the bottle on a machine of Railcraft's charge network crashes the game.
 */
@Mixin(EntityTimeAccelerator.class)
public abstract class EntityTimeAcceleratorMixin extends Entity {

    private EntityTimeAcceleratorMixin(World world) {
        super(world);
    }

    @WrapOperation(
        method = "onEntityUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ITickable;update()V"))
    private void pepesmending$tickMekanism(ITickable tile, Operation<Void> original) {
        if (!world.isRemote && tile instanceof ExtraTickable machine) machine.pepesmending$extraTick();
        else original.call(tile);
    }

    @WrapWithCondition(
        method = "onEntityUpdate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/Block;randomTick(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;Ljava/util/Random;)V"))
    private boolean pepesmending$onlyOnServer(Block block, World world, BlockPos pos, IBlockState state,
        Random random) {
        return !world.isRemote;
    }

}
