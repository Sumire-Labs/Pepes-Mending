package com.sumirelabs.pepesmending.mixin.mekanism;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.sumirelabs.pepesmending.mekanism.ScreenTexture;

import mekanism.multiblockmachine.client.MultiblockMachineClientProxy;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

/**
 * Makes every launch faster and frees 256 MB of video memory.
 * <p>
 * Mekanism loads the screen texture of the Large Solar Neutron Activator at startup. It has 8192x8192 pixels, but the
 * model only shows 768x128 of them. {@link ModelLargeSolarNeutronActivatorMixin} draws the smaller texture.
 */
@Mixin(value = MultiblockMachineClientProxy.class, remap = false)
public abstract class MultiblockMachineClientProxyMixin {

    @Redirect(
        method = "registerTESRs",
        at = @At(
            value = "INVOKE",
            target = "Lmekanism/client/render/MekanismRenderer;bindTexture(Lnet/minecraft/util/ResourceLocation;)V"))
    private void pepesmending$loadUsedPart(ResourceLocation screen) {
        Minecraft.getMinecraft().getTextureManager().loadTexture(screen, new ScreenTexture(screen));
    }

}
