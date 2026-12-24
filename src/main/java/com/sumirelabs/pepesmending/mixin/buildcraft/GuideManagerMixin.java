package com.sumirelabs.pepesmending.mixin.buildcraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;

import buildcraft.lib.client.guide.GuiGuide;
import buildcraft.lib.client.guide.GuideManager;
import buildcraft.lib.client.guide.parts.contents.PageLink;
import buildcraft.lib.misc.search.ISuffixArray;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResourceManager;

/**
 * Leaves the pages of the guide book unloaded until someone opens the book.
 * <p>
 * BuildCraft builds every page at startup and after each resource reload, including the recipes of every item in them.
 * Only the open book uses them. The names and the list of books come from another registry, which still loads at
 * startup. {@link ClientProxyMixin} loads the pages.
 */
@Mixin(value = GuideManager.class, remap = false)
public abstract class GuideManagerMixin {

    /** Filled at the end of a load, so null means that the pages are missing or outdated. */
    @Shadow public ISuffixArray<PageLink> quickSearcher;

    @Unique private int pepesmending$resourceReloads;

    @Inject(
        method = "onResourceManagerReload(Lnet/minecraft/client/resources/IResourceManager;)V",
        at = @At("HEAD"),
        cancellable = true,
        remap = true)
    private void pepesmending$loadLater(IResourceManager resourceManager, CallbackInfo ci) {
        pepesmending$resourceReloads++;
        // An open book needs its pages now.
        if (Minecraft.getMinecraft().currentScreen instanceof GuiGuide) return;
        quickSearcher = null;
        ci.cancel();
    }

    /**
     * Both registries open every mod file, a large part of the load. BuildCraft already does that at startup, right
     * before it registers the guide for resource reloads. The registration counts as the first reload, so the
     * registries are current until the second one.
     */
    @WrapWithCondition(
        method = "reload0",
        at = {
            @At(value = "INVOKE", target = "Lbuildcraft/lib/guide/GuideBookRegistry;reload()V"),
            @At(value = "INVOKE", target = "Lbuildcraft/lib/client/guide/GuidePageRegistry;reload()V") },
        require = 2)
    private boolean pepesmending$registriesOutdated(@Coerce Object registry) {
        return quickSearcher != null || pepesmending$resourceReloads > 1;
    }

}
