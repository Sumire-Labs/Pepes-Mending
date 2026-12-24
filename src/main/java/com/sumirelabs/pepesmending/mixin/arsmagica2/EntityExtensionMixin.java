package com.sumirelabs.pepesmending.mixin.arsmagica2;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import am2.common.extensions.EntityExtension;

/**
 * Lets burnout wear off for players who have no magic level yet.
 * <p>
 * Ars Magica 2 multiplies the burnout recovery by the magic level, so at level 0 it never recovers. Liquid essence still
 * adds burnout at level 0, and burnout above 75% drains hunger every tick, even after death or a relog.
 */
@Mixin(value = EntityExtension.class, remap = false)
public abstract class EntityExtensionMixin {

    @ModifyExpressionValue(
        method = "manaBurnoutTick",
        at = @At(value = "INVOKE", target = "Lam2/common/extensions/EntityExtension;getCurrentLevel()I"))
    private int pepesmending$recoverAtLevelZero(int level) {
        return Math.max(1, level);
    }

}
