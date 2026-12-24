package com.sumirelabs.pepesmending.mixin.minecraft;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import net.minecraft.item.EnumDyeColor;

/**
 * Gives dedicated servers {@code getColorValue}, see {@link EntityServerMixin}. Ars Magica 2's Colour modifier uses it.
 */
@Mixin(EnumDyeColor.class)
public abstract class EnumDyeColorServerMixin {

    @Shadow @Final private int colorValue;

    @Unique(silent = true)
    public int func_193350_e() {
        return colorValue;
    }

}
