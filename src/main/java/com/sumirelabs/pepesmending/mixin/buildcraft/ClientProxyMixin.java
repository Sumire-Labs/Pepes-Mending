package com.sumirelabs.pepesmending.mixin.buildcraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import buildcraft.lib.BCLibProxy;
import buildcraft.lib.client.guide.GuiGuide;
import buildcraft.lib.client.guide.GuideManager;

/** Loads the pages that {@link GuideManagerMixin} left out, right before the guide book opens. */
@Mixin(value = BCLibProxy.ClientProxy.class, remap = false)
public abstract class ClientProxyMixin {

    /** Loading replaces the book objects, so it has to happen before the screen looks its book up. */
    @Inject(method = "getClientGuiElement", at = @At(value = "NEW", target = "buildcraft/lib/client/guide/GuiGuide"))
    private void pepesmending$loadGuide(CallbackInfoReturnable<GuiGuide> cir) {
        if (GuideManager.INSTANCE.quickSearcher == null) GuideManager.INSTANCE.reload();
    }

}
