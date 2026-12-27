package com.sumirelabs.pepesmending.mixin.modularui;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.cleanroommc.modularui.drawable.GuiDraw;
import com.cleanroommc.modularui.utils.Platform;

/**
 * Fixes icons that other mods draw into tooltips, such as Thaumcraft's aspects, being plain colored squares.
 * <p>
 * ModularUI turns textures off to draw the background. Minecraft turns them back on afterwards, ModularUI didn't.
 */
@Mixin(value = GuiDraw.class, remap = false)
public abstract class GuiDrawMixin {

    @Inject(method = "drawTooltipBackground", at = @At("RETURN"))
    private static void pepesmending$turnTexturesOn(CallbackInfo ci) {
        Platform.setupDrawTex();
    }

}
