package com.sumirelabs.pepesmending.mixin.modularui;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.cleanroommc.modularui.api.drawable.ITextLine;
import com.cleanroommc.modularui.drawable.text.RichTextCompiler;
import com.sumirelabs.pepesmending.modularui.LineEnds;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;

/** Remembers which drawn lines belong to the same line of the text, for {@link RichTooltipMixin}. */
@Mixin(value = RichTextCompiler.class, remap = false)
public abstract class RichTextCompilerMixin implements LineEnds {

    @Shadow private List<ITextLine> lines;

    @Unique private final IntList pepesmending$lineEnds = new IntArrayList();

    @Inject(method = "reset", at = @At("HEAD"))
    private void pepesmending$startOver(CallbackInfo ci) {
        pepesmending$lineEnds.clear();
    }

    /** Colors and other formatting only end together with a line of the text. */
    @Inject(
        method = "compile",
        at = @At(value = "INVOKE", target = "Lcom/cleanroommc/modularui/drawable/text/FormattingState;reset()V"))
    private void pepesmending$endLine(CallbackInfo ci) {
        pepesmending$lineEnds.add(lines.size());
    }

    @Override
    public IntList pepesmending$getLineEnds() {
        return pepesmending$lineEnds;
    }

}
