package com.sumirelabs.pepesmending.mixin.journeymap;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

/**
 * Fixes a crash when a window of ModularUI opens while one of JourneyMap's popups is open.
 * <p>
 * The popup reacts to being replaced by closing all windows, while the new one is still opening. ModularUI then
 * disposes of a window that was never closed, which throws. This tells the popup that it is already being closed. Its
 * own buttons close it in another way and still work.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @WrapOperation(
        method = "displayGuiScreen",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiScreen;onGuiClosed()V"))
    private void pepesmending$closePopup(GuiScreen replaced, Operation<Void> original) {
        if (replaced instanceof LayeredScreenAccessor popup) popup.pepesmending$setClosing(true);
        original.call(replaced);
    }

}
