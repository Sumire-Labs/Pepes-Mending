package com.sumirelabs.pepesmending.mixin.astralsorcery;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.resources.IResourceManager;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.LoaderState;

/**
 * Keeps Astral Sorcery from loading its textures twice at startup.
 * <p>
 * It loads about 90 textures in pre-init. When a mod such as Unlimited Chisel Works reloads the resources after that,
 * it deletes them all and loads the same files again.
 */
@Pseudo
@Mixin(targets = "hellfirepvp.astralsorcery.client.util.resource.AssetLibrary", remap = false)
public abstract class AssetLibraryMixin {

    @Unique private static boolean pepesmending$loaded;

    @Inject(
        method = "func_110549_a(Lnet/minecraft/client/resources/IResourceManager;)V",
        at = @At("HEAD"),
        cancellable = true)
    private void pepesmending$loadOnce(IResourceManager resourceManager, CallbackInfo ci) {
        if (pepesmending$loaded && Loader.instance().isInState(LoaderState.PREINITIALIZATION)) ci.cancel();
        pepesmending$loaded = true;
    }

}
