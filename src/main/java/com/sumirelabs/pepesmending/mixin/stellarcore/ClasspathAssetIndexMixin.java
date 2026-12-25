package com.sumirelabs.pepesmending.mixin.stellarcore;

import java.io.File;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.LoaderState;

/**
 * Completes StellarCore's list of all files, so that {@link DefaultResourcePackMixin} can trust it.
 * <p>
 * StellarCore makes the list only once, when something first looks for a file. Cleanroom does that for its font, before
 * the mods are on the class path, so the files of most mods were missing. It also did not trust a list as soon as one jar
 * on the class path does not exist, which is normal.
 */
@Pseudo
@Mixin(targets = "github.kasuminova.stellarcore.client.resource.ClasspathAssetIndex", remap = false)
public abstract class ClasspathAssetIndexMixin {

    @Inject(method = "prewarmAsync", at = @At("HEAD"), cancellable = true)
    private static void pepesmending$waitForMods(Iterable<String> namespaces, CallbackInfo ci) {
        if (!Loader.instance().hasReachedState(LoaderState.PREINITIALIZATION)) ci.cancel();
    }

    @ModifyReturnValue(method = "toFile", at = @At("RETURN"))
    private static File pepesmending$skipMissing(File jar) {
        return jar == null || jar.exists() ? jar : null;
    }

}
