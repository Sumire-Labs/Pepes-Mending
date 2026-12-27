package com.sumirelabs.pepesmending.mixin.modularui;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.cleanroommc.modularui.api.drawable.ITextLine;
import com.cleanroommc.modularui.drawable.text.RichText;

@Mixin(value = RichText.class, remap = false)
public interface RichTextAccessor {

    /** The lines after the last time they were wrapped. */
    @Accessor("cachedText")
    List<ITextLine> pepesmending$getDrawnLines();

}
