package com.sumirelabs.pepesmending.mixin.moreplanets;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.stevekung.moreplanets.moons.koentus.blocks.BlockCreep;

/** Stops Gravity Creep from freezing the server. It has the same bug as the ore, see {@link BlockAntiGravityOreMixin}. */
@Mixin(value = BlockCreep.class, remap = false)
public abstract class BlockCreepMixin {

    @ModifyExpressionValue(
        method = "checkFloatable",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/BlockPos;getY()I", ordinal = 2, remap = true))
    private int pepesmending$stopAtTop(int y) {
        return y < 256 ? y : 0;
    }

}
