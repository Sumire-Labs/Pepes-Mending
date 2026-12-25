package com.sumirelabs.pepesmending.mixin.ic2;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import ic2.core.item.tool.ItemToolPainter;
import ic2.core.util.Ic2Color;

/**
 * Fixes the Recycler's JEI/HEI page, which was empty. It lists every item with the damage value that means "any
 * damage". The Painter looks up a color for that value and fails, because there are only 16.
 */
@Mixin(value = ItemToolPainter.class, remap = false)
public abstract class ItemToolPainterMixin {

    @ModifyExpressionValue(
        method = "getColor",
        at = @At(
            value = "INVOKE",
            target = "Lic2/core/item/tool/ItemToolPainter;getMetadata(Lnet/minecraft/item/ItemStack;)I"))
    private int pepesmending$noColorForOtherDamage(int metadata) {
        return metadata > Ic2Color.values.length ? 0 : metadata;
    }

}
