package com.sumirelabs.pepesmending.mixin.slashblade;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import mods.flammpfeil.slashblade.specialeffect.BlastEdge;
import net.minecraft.entity.EntityLivingBase;

/**
 * Makes ticks shorter for every living entity.
 * <p>
 * The Blast Edge effect checked whether an entity stands in the rain before it checked whether it has the effect at
 * all.
 */
@Mixin(value = BlastEdge.class, remap = false)
public abstract class BlastEdgeMixin {

    @WrapOperation(
        method = "onLivingUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;isWet()Z", remap = true))
    private boolean pepesmending$checkEffectFirst(EntityLivingBase target, Operation<Boolean> original,
                                                  @Local(ordinal = 0) int level) {
        return level < 0 && original.call(target);
    }

}
