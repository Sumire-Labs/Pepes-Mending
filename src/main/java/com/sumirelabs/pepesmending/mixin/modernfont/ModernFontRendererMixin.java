package com.sumirelabs.pepesmending.mixin.modernfont;

import java.util.stream.IntStream;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.sumirelabs.pepesmending.modernfont.CodePoints;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.VertexFormat;

/**
 * Draws text faster.
 * <p>
 * Every letter was sent to the graphics card on its own. Now letters are drawn together until the color changes, a line
 * has to be drawn or the text ends.
 */
@Pseudo
@Mixin(targets = "com.aoyama.modernfont.font.renderer.ModernFontRenderer", remap = false)
public abstract class ModernFontRendererMixin {

    /** Whether letters wait in the buffer. */
    @Unique private boolean pepesmending$waiting;

    @WrapOperation(
        method = "drawGlyph",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/BufferBuilder;begin(ILnet/minecraft/client/renderer/vertex/VertexFormat;)V",
            remap = true))
    private void pepesmending$beginOnce(BufferBuilder buffer, int mode, VertexFormat format, Operation<Void> original) {
        if (pepesmending$waiting) return;
        original.call(buffer, mode, format);
        pepesmending$waiting = true;
    }

    @WrapWithCondition(
        method = "drawGlyph",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Tessellator;draw()V", remap = true))
    private boolean pepesmending$drawLater(Tessellator tessellator) {
        return false;
    }

    @Inject(method = { "applyColor", "drawDecorationLine" }, at = @At("HEAD"))
    private void pepesmending$drawBeforeChange(CallbackInfo ci) {
        pepesmending$drawLetters();
    }

    /** The first call sets the blending for the text, the second one restores it. */
    @Inject(
        method = "drawStringInternal",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/GlStateManager;tryBlendFuncSeparate(IIII)V",
            ordinal = 1,
            remap = true))
    private void pepesmending$drawAtEnd(CallbackInfo ci) {
        pepesmending$drawLetters();
    }

    @Unique
    private void pepesmending$drawLetters() {
        if (!pepesmending$waiting) return;
        pepesmending$waiting = false;
        Tessellator.getInstance().draw();
    }

    /** Nothing uses the stream, because {@link #pepesmending$splitText} replaces the only call on it. */
    @WrapOperation(
        method = { "drawStringInternal", "registerRequiredGlyphs", "getStringWidth", "getRendererStringWidth" },
        at = @At(value = "INVOKE", target = "Ljava/lang/String;codePoints()Ljava/util/stream/IntStream;"))
    private IntStream pepesmending$skipStream(String text, Operation<IntStream> original) {
        return null;
    }

    @WrapOperation(
        method = { "drawStringInternal", "registerRequiredGlyphs", "getStringWidth", "getRendererStringWidth" },
        at = @At(value = "INVOKE", target = "Ljava/util/stream/IntStream;toArray()[I"))
    private int[] pepesmending$splitText(IntStream stream, Operation<int[]> original,
        @Local(argsOnly = true) String text) {
        return CodePoints.of(text);
    }

}
