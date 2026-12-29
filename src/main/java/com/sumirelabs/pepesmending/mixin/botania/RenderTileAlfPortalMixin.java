package com.sumirelabs.pepesmending.mixin.botania;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;

import net.minecraftforge.client.MinecraftForgeClient;
import vazkii.botania.client.render.tile.RenderTileAlfPortal;

/**
 * Leaves blending on for the translucent things that are drawn after the film of the Elven Gateway.
 */
@Mixin(RenderTileAlfPortal.class)
public abstract class RenderTileAlfPortalMixin {

    @WrapWithCondition(
        method = "render(Lvazkii/botania/common/block/tile/TileAlfPortal;DDDFIF)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GlStateManager;disableBlend()V"))
    private boolean pepesmending$keepBlending() {
        return MinecraftForgeClient.getRenderPass() != 1;
    }

}
