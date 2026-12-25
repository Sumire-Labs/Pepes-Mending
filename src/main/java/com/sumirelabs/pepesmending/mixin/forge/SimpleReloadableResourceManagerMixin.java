package com.sumirelabs.pepesmending.mixin.forge;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.sumirelabs.pepesmending.forge.QuietReload;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.SimpleReloadableResourceManager;

/** Implements {@link QuietReload}. The packs are the same and in the same order as after a normal reload. */
@Mixin(SimpleReloadableResourceManager.class)
public abstract class SimpleReloadableResourceManagerMixin implements QuietReload {

    @Unique private boolean pepesmending$quiet;

    @Override
    public void pepesmending$updatePacks() {
        pepesmending$quiet = true;
        try {
            Minecraft.getMinecraft().refreshResources();
        } finally {
            pepesmending$quiet = false;
        }
    }

    @WrapWithCondition(
        method = "reloadResources",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/resources/SimpleReloadableResourceManager;notifyReloadListeners()V"))
    private boolean pepesmending$reload(SimpleReloadableResourceManager manager) {
        return !pepesmending$quiet;
    }

}
