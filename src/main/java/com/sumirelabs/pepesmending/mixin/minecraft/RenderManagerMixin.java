package com.sumirelabs.pepesmending.mixin.minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.sumirelabs.pepesmending.minecraft.FrameView;

import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;

/** Finds the entity that shifts the contents of pipes and machines, see {@link FrameView}. */
@Mixin(RenderManager.class)
public abstract class RenderManagerMixin {

    @Inject(method = "renderEntityStatic", at = @At("RETURN"))
    private void pepesmending$checkView(Entity entity, float partialTicks, boolean debug, CallbackInfo ci) {
        FrameView.afterEntity(entity);
    }

}
