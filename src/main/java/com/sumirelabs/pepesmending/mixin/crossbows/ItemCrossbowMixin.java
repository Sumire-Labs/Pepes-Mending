package com.sumirelabs.pepesmending.mixin.crossbows;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.sugar.Local;

/** Fixes crossbows with Quick Charge, which have loading sounds of their own but always played the normal one. */
@Pseudo
@Mixin(targets = "net.smileycorp.crossbows.common.item.ItemCrossbow", remap = false)
public abstract class ItemCrossbowMixin {

    @ModifyArg(
        method = "onUsingTick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/smileycorp/crossbows/common/item/ItemCrossbow;getStartSound(I)Lnet/minecraft/util/SoundEvent;"))
    private int pepesmending$useLevel(int none, @Local(ordinal = 1) int quickCharge) {
        return quickCharge;
    }

}
