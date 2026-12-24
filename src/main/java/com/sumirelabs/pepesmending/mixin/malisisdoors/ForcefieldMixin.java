package com.sumirelabs.pepesmending.mixin.malisisdoors;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.sugar.Local;

import net.malisis.core.util.multiblock.AABBMultiBlock;
import net.malisis.doors.block.Forcefield;

/** Fixes a crash when right-clicking a force field that has lost its size. */
@Mixin(Forcefield.class)
public abstract class ForcefieldMixin {

    @Inject(
        method = "onBlockActivated",
        at = @At(
            value = "INVOKE",
            target = "Lnet/malisis/core/util/multiblock/AABBMultiBlock;getRelativeBoundingBox(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/util/math/AxisAlignedBB;",
            remap = false),
        cancellable = true)
    private void pepesmending$ignoreBroken(CallbackInfoReturnable<Boolean> cir, @Local AABBMultiBlock size) {
        if (size == null) cir.setReturnValue(true);
    }

}
