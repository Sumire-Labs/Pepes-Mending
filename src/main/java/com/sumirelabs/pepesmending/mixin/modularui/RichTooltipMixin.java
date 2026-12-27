package com.sumirelabs.pepesmending.mixin.modularui;

import java.awt.Rectangle;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.cleanroommc.modularui.api.drawable.ITextLine;
import com.cleanroommc.modularui.drawable.text.RichText;
import com.cleanroommc.modularui.drawable.text.TextRenderer;
import com.cleanroommc.modularui.screen.RichTooltip;
import com.cleanroommc.modularui.screen.viewport.GuiContext;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.sumirelabs.pepesmending.modularui.DrawnLines;

/**
 * Fixes icons that other mods draw into tooltips, such as Thaumcraft's aspects, covering the text.
 * <p>
 * Mods find the place for their icons by counting lines. Minecraft tells them the lines as they are drawn, but ModularUI
 * those before wrapping, so every wrapped line moved the icons down by one.
 */
@Mixin(value = RichTooltip.class, remap = false)
public abstract class RichTooltipMixin {

    /**
     * Wraps the lines only once if they fit. ModularUI measures them and then wraps them again at exactly their own
     * width. The width of a text and that of its letters are rounded differently, so with Aoyama's Modern Font the
     * longest line did not fit into itself and lost its last word to the next line.
     */
    @WrapOperation(
        method = "draw(Lcom/cleanroommc/modularui/screen/viewport/GuiContext;Lnet/minecraft/item/ItemStack;)V",
        at = @At(
            value = "INVOKE",
            target = "Lcom/cleanroommc/modularui/drawable/text/RichText;compileAndDraw(Lcom/cleanroommc/modularui/drawable/text/TextRenderer;Lcom/cleanroommc/modularui/screen/viewport/GuiContext;Z)Ljava/util/List;",
            ordinal = 1))
    private List<ITextLine> pepesmending$wrapOnce(RichText text, TextRenderer renderer, GuiContext context,
        boolean simulate, Operation<List<ITextLine>> original, @Local Rectangle area,
        @Share("lines") LocalRef<List<String>> lines) {
        boolean fits = (int) renderer.getLastTrimmedWidth() <= area.width;
        List<ITextLine> drawn = fits ? ((RichTextAccessor) text).pepesmending$getDrawnLines()
            : original.call(text, renderer, context, simulate);
        lines.set(DrawnLines.of(text.getAsStrings(), drawn));
        return drawn;
    }

    /** The first call is for the event before the lines are wrapped, where Minecraft doesn't wrap them either. */
    @ModifyExpressionValue(
        method = "draw(Lcom/cleanroommc/modularui/screen/viewport/GuiContext;Lnet/minecraft/item/ItemStack;)V",
        at = { @At(
            value = "INVOKE",
            target = "Lcom/cleanroommc/modularui/drawable/text/RichText;getAsStrings()Ljava/util/List;",
            ordinal = 1),
            @At(
                value = "INVOKE",
                target = "Lcom/cleanroommc/modularui/drawable/text/RichText;getAsStrings()Ljava/util/List;",
                ordinal = 2),
            @At(
                value = "INVOKE",
                target = "Lcom/cleanroommc/modularui/drawable/text/RichText;getAsStrings()Ljava/util/List;",
                ordinal = 3) })
    private List<String> pepesmending$tellDrawnLines(List<String> original,
        @Share("lines") LocalRef<List<String>> lines) {
        return lines.get();
    }

}
