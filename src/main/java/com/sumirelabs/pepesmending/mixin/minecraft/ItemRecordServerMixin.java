package com.sumirelabs.pepesmending.mixin.minecraft;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import net.minecraft.item.ItemRecord;
import net.minecraft.util.text.translation.I18n;

/**
 * Gives dedicated servers {@code getRecordNameLocal}, see {@link EntityServerMixin}. The One Probe uses it for
 * jukeboxes.
 */
@Mixin(ItemRecord.class)
@SuppressWarnings("deprecation")
public abstract class ItemRecordServerMixin {

    @Shadow @Final private String displayName;

    @Unique(silent = true)
    public String func_150927_i() {
        return I18n.translateToLocal(displayName);
    }

}
