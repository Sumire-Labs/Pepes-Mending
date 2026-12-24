package com.sumirelabs.pepesmending.mixin.slashblade;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import mods.flammpfeil.slashblade.client.model.BladeSpecialRender;

/**
 * Keeps the durability gauge visible in the hotbar when Gnetum caches the HUD.
 * <p>
 * SlashBlade switches to additive blending with a raw GL call and back again through {@code OpenGlHelper}. Gnetum routes
 * the second call to {@code GlStateManager}, which skips it because its cache never saw the first one.
 */
@Mixin(value = BladeSpecialRender.class, remap = false)
public abstract class BladeSpecialRenderMixin {

    /**
     * The method restores all GL attributes at the end, so the {@code GlStateManager} cache stays correct.
     * <p>
     * The alpha factors passed in are ignored on purpose. SlashBlade asks for {@code GL_ONE, GL_ZERO}, which would
     * overwrite the alpha of Gnetum's cached HUD. Gnetum swaps them for the ones used here, but this call bypasses it.
     */
    @Redirect(
        method = "render()Z",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/OpenGlHelper;glBlendFunc(IIII)V",
            remap = true))
    private void pepesmending$setBlendDirectly(int src, int dst, int srcAlpha, int dstAlpha) {
        GL14.glBlendFuncSeparate(src, dst, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
    }

}
