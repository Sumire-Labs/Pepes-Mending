package com.sumirelabs.pepesmending.mixin.stellarcore;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;

/**
 * Saves positions and other numbers as they are.
 * <p>
 * StellarCore shares whole numbers in saved data. It also took numbers that are almost whole, and cut off the rest, so
 * something at a height of 63.99999999999999 was saved at 63, one block lower.
 */
@Pseudo
@Mixin(targets = "github.kasuminova.stellarcore.common.pool.NBTTagPrimitivePool", remap = false)
public abstract class NBTTagPrimitivePoolMixin {

    @ModifyReturnValue(method = "isFloatInteger", at = @At("RETURN"))
    private static boolean pepesmending$onlyWholeFloats(boolean original, @Local(argsOnly = true) float value) {
        return Float.floatToRawIntBits(value) == Float.floatToRawIntBits((int) value);
    }

    @ModifyReturnValue(method = "isDoubleInteger", at = @At("RETURN"))
    private static boolean pepesmending$onlyWholeDoubles(boolean original, @Local(argsOnly = true) double value) {
        return Double.doubleToRawLongBits(value) == Double.doubleToRawLongBits((int) value);
    }

}
