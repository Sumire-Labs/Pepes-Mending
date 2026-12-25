package com.sumirelabs.pepesmending.mixin.forge;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.sumirelabs.pepesmending.forge.QuietReload;

import net.minecraftforge.client.resource.IResourceType;
import net.minecraftforge.fml.client.FMLClientHandler;

/**
 * Keeps Quark and Aqua Acrobatics from reloading all resources at startup.
 * <p>
 * Both add a resource pack with a few textures and ask Forge to reload only textures. By default Forge reloads
 * everything instead, such as all languages and fonts. No texture of Minecraft is loaded yet, so adding the pack is
 * enough.
 */
@Pseudo
@Mixin(
    targets = { "vazkii.quark.base.proxy.ClientProxy", "sheg1_steparm.aquaacrobaticsunofficial.proxy.ClientProxy" },
    remap = false)
public abstract class TexturePackProxyMixin {

    @Redirect(
        method = "preInit",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraftforge/fml/client/FMLClientHandler;refreshResources([Lnet/minecraftforge/client/resource/IResourceType;)V"))
    private void pepesmending$addPack(FMLClientHandler client, IResourceType... types) {
        QuietReload.updatePacks();
    }

}
