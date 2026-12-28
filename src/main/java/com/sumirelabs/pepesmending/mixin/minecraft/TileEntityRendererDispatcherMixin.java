package com.sumirelabs.pepesmending.mixin.minecraft;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.tileentity.TileEntity;

/**
 * Hides the back sides of every block entity again. Many renderers, such as those of skulls and Mekanism's Energy
 * Cubes, show them and never undo it. Flat parts of the next model then flicker, because their two sides are in the
 * same place.
 */
@Mixin(TileEntityRendererDispatcher.class)
public abstract class TileEntityRendererDispatcherMixin {

    /** Minecraft resets the light and the color here. */
    @Inject(
        method = "render(Lnet/minecraft/tileentity/TileEntity;FI)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/RenderHelper;enableStandardItemLighting()V"))
    private void pepesmending$hideBackSides(TileEntity block, float partialTicks, int destroyStage, CallbackInfo ci) {
        GlStateManager.enableCull();
        // Does nothing above if a mod went around GlStateManager, as Ars Magica 2 and Thaumcraft do.
        GL11.glEnable(GL11.GL_CULL_FACE);
    }

}
