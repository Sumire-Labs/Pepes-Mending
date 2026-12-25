package com.sumirelabs.pepesmending.mixin.modernfont;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.sumirelabs.pepesmending.modernfont.ChangedRows;

/** Remembers where {@link GlyphAtlasTextureMixin} finds the new letters. */
@Pseudo
@Mixin(targets = "com.aoyama.modernfont.font.glyph.GlyphAtlas", remap = false)
public abstract class GlyphAtlasMixin {

    /** The empty space around each letter. Its soft edge may reach into it. */
    @Unique private static final int PEPESMENDING$PADDING = 2;

    @Shadow private int cursorY;
    @Shadow private int currentRowHeight;

    @Inject(
        method = "addGlyph",
        at = @At(
            value = "FIELD",
            target = "Lcom/aoyama/modernfont/font/glyph/GlyphAtlas;dirty:Z",
            opcode = Opcodes.PUTFIELD))
    private void pepesmending$noteRows(CallbackInfoReturnable<?> cir) {
        ChangedRows.add(cursorY - PEPESMENDING$PADDING, cursorY + currentRowHeight + PEPESMENDING$PADDING);
    }

    @Inject(method = "clearDirty", at = @At("HEAD"))
    private void pepesmending$forgetRows(CallbackInfo ci) {
        ChangedRows.clear();
    }

}
