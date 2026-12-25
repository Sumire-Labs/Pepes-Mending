package com.sumirelabs.pepesmending.mixin.forge;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.sumirelabs.pepesmending.forge.SavedRegistries;

import net.minecraftforge.registries.ForgeRegistry;

/** Drops the {@link SavedRegistries} when a registry can change. All other changes fail while it is locked. */
@Mixin(value = ForgeRegistry.class, remap = false)
public abstract class ForgeRegistryMixin {

    @Inject(method = { "block", "sync", "unfreeze" }, at = @At("HEAD"))
    private void pepesmending$forget(CallbackInfo ci) {
        SavedRegistries.forget();
    }

}
