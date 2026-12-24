package com.sumirelabs.pepesmending.mixin.techguns;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.block.state.IBlockState;
import techguns.blocks.machines.BasicMachine;
import techguns.tileentities.BasicInventoryTileEnt;

/**
 * Compares a machine's state with the properties of the block it really stands in.
 * <p>
 * Techguns guesses the block from whether the machine rotates. The guess is wrong for the turret, dungeon scanner,
 * dungeon generator and armor bench, so asking for the property throws. The client asks whenever the server sends a
 * loaded chunk again, for example after a respawn nearby.
 */
@Mixin(value = BasicInventoryTileEnt.class, remap = false)
public abstract class BasicInventoryTileEntMixin {

    /** Both states belong to the same block here, the method checks that first. */
    @ModifyExpressionValue(
        method = "shouldRefresh",
        at = @At(
            value = "INVOKE",
            target = "Ltechguns/tileentities/BasicInventoryTileEnt;getMachineBlockType()Ltechguns/blocks/machines/BasicMachine;"))
    private BasicMachine<?> pepesmending$useActualBlock(BasicMachine<?> guessed,
        @Local(argsOnly = true, ordinal = 1) IBlockState newState) {
        return newState.getBlock() instanceof BasicMachine<?> actual ? actual : guessed;
    }

}
