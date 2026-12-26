package com.sumirelabs.pepesmending.mixin.arsmagica2;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import am2.client.gui.AMIngameGUI;
import net.minecraft.client.renderer.GlStateManager;

/**
 * Keeps enchanted armor from turning into purple shapes in the armor display.
 * <p>
 * The affinity icon, which is drawn first, switches blending off. Every armor icon then restores the GL attributes from
 * before it, so blending goes off again without {@code GlStateManager} noticing, and the next icon can't switch it on.
 * The enchantment glint covers the icon instead of shining on it.
 */
@Mixin(value = AMIngameGUI.class, remap = false)
public abstract class AMIngameGUIMixin {

    /** Switching it off first makes sure that switching it on reaches OpenGL. */
    @Inject(
        method = "RenderArmorStatus",
        at = @At(
            value = "INVOKE",
            target = "Lam2/client/gui/AMGuiHelper;DrawItemAtXY(Lnet/minecraft/item/ItemStack;FFFF)V"))
    private void pepesmending$blendIcon(CallbackInfo ci) {
        GlStateManager.disableBlend();
        GlStateManager.enableBlend();
    }

}
