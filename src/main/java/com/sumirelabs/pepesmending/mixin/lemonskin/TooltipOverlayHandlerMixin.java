package com.sumirelabs.pepesmending.mixin.lemonskin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.util.text.TextFormatting;

/**
 * Fixes the food icons covering the last line of a tooltip.
 * <p>
 * LemonSkin leaves two empty lines for them and expects those to be the last ones. ModularUI adds the name of the mod
 * below, for example in the tooltips of backpacks.
 */
@Pseudo
@Mixin(targets = "ua.myxazaur.lemonskin.client.TooltipOverlayHandler", remap = false)
public abstract class TooltipOverlayHandlerMixin {

    /** What LemonSkin puts into its empty lines. Those of other mods, such as Thaumcraft, have normal spaces. */
    @Unique private static final String PEPESMENDING$EMPTY_LINE = "\u00A0";

    @WrapOperation(method = "renderModern", at = @At(value = "INVOKE", target = "Ljava/util/List;size()I"))
    private int pepesmending$endAtEmptyLines(List<String> lines, Operation<Integer> original) {
        int size = original.call(lines);
        for (int end = size; end > 0; end--) {
            String line = TextFormatting.getTextWithoutFormattingCodes(lines.get(end - 1));
            if (PEPESMENDING$EMPTY_LINE.equals(line)) return end;
        }
        return size;
    }

}
