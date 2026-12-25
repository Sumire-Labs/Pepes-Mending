package com.sumirelabs.pepesmending.mixin.arcanearchives;

import java.awt.image.BufferedImage;
import java.awt.image.WritableRaster;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.aranaira.arcanearchives.util.TintUtils;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

/**
 * Fixes over a thousand errors in the log at every launch. Arcane Archives reads the colors of ingots from their
 * textures, but only understands images without transparency or a palette, which is hardly any. It finds no colors, so
 * it tries again at the next launch. This lets Java convert the colors.
 */
@Mixin(value = TintUtils.class, remap = false)
public abstract class TintUtilsMixin {

    @WrapOperation(
        method = "generate",
        at = @At(value = "INVOKE", target = "Ljava/awt/image/WritableRaster;getPixel(II[I)[I"))
    private static int[] pepesmending$readAnyFormat(WritableRaster raster, int x, int y, int[] buffer,
        Operation<int[]> original, @Local BufferedImage image) {
        int color = image.getRGB(x, y);
        return new int[] { color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF };
    }

}
