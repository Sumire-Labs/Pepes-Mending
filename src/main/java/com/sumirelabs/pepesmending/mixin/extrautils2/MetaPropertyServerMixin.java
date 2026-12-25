package com.sumirelabs.pepesmending.mixin.extrautils2;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.google.common.base.Optional;

import com.rwtema.extrautils2.backend.IMetaProperty;
import net.minecraft.block.properties.IProperty;

/**
 * Fixes errors on dedicated servers when a mod reads a block property of Extra Utilities 2. Machines got stuck in Blood
 * Magic's Sigil of Transposition, and BuildCraft logs 11 of these errors at every start.
 * <p>
 * The method that reads the value of a property is marked as client-only by mistake, so a dedicated server removes it.
 * This adds it back.
 */
@Mixin(IMetaProperty.Wrap.class)
public abstract class MetaPropertyServerMixin<T extends Comparable<T>> implements IProperty<T> {

    @Shadow(remap = false) @Final IProperty<T> base;

    @Override
    public Optional<T> parseValue(String value) {
        return base.parseValue(value);
    }

}
