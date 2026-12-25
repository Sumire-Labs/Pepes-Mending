package com.sumirelabs.pepesmending.mixin.journeymap;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.sugar.Local;

import journeymap.client.event.handlers.ScreenEventHandler;
import net.minecraft.client.gui.GuiScreen;

/**
 * Makes the minimap behind open windows as fast as without them.
 * <p>
 * JourneyMap treats it like the preview in its own settings and collects the mobs, waypoints and map tiles again in
 * every frame. Without a window it does that only now and then, usually not more than twice a second.
 */
@Mixin(value = ScreenEventHandler.class, remap = false)
public abstract class ScreenEventHandlerMixin {

    @ModifyArg(
        method = "onScreenPreRender",
        at = @At(value = "INVOKE", target = "Ljourneymap/client/ui/minimap/MiniMap;drawMap(Z)V"))
    private boolean pepesmending$previewOnlyInSettings(boolean preview, @Local(argsOnly = true) GuiScreen screen) {
        return preview && screen.getClass().getName().startsWith("journeymap.");
    }

}
