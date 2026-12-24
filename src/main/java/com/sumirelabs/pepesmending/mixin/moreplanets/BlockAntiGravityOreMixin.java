package com.sumirelabs.pepesmending.mixin.moreplanets;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.stevekung.moreplanets.moons.koentus.blocks.BlockAntiGravityOre;
import com.stevekung.moreplanets.utils.blocks.BlockCompressedMetal;

/**
 * Stops anti-gravity ores and the Block of Anti Gravity Fragments from freezing the server.
 * <p>
 * Next to chunks that aren't loaded, the block looks for the place it floats to at once. That search goes up, but only
 * ends at the bottom of the world, so under an open sky it goes on for two billion blocks.
 */
@Mixin(value = { BlockAntiGravityOre.class, BlockCompressedMetal.class }, remap = false)
public abstract class BlockAntiGravityOreMixin {

    @ModifyExpressionValue(
        method = "checkFallable",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/BlockPos;getY()I", ordinal = 2, remap = true))
    private int pepesmending$stopAtTop(int y) {
        return y < 256 ? y : 0;
    }

}
