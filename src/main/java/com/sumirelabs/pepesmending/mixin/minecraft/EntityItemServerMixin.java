package com.sumirelabs.pepesmending.mixin.minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import net.minecraft.entity.item.EntityItem;

/** Gives dedicated servers {@code getAge}, see {@link EntityServerMixin}. Ars Magica 2's Lightning Charm uses it. */
@Mixin(EntityItem.class)
public abstract class EntityItemServerMixin {

    @Shadow private int age;

    @Unique(silent = true)
    public int func_174872_o() {
        return age;
    }

}
