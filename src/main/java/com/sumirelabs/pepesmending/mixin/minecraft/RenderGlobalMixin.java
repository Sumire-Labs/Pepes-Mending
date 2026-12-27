package com.sumirelabs.pepesmending.mixin.minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.sumirelabs.pepesmending.minecraft.FrameView;

import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockRenderLayer;

/**
 * Keeps the contents of pipes and machines where the blocks are, see {@link FrameView}.
 * <p>
 * The priority makes this apply after Celeritas, which replaces {@code renderBlockLayer}.
 */
@Mixin(value = RenderGlobal.class, priority = 1500)
public abstract class RenderGlobalMixin {

    @Inject(
        method = "renderBlockLayer(Lnet/minecraft/util/BlockRenderLayer;DILnet/minecraft/entity/Entity;)I",
        at = @At("HEAD"))
    private void pepesmending$rememberView(BlockRenderLayer layer, double partialTicks, int pass, Entity camera,
        CallbackInfoReturnable<Integer> cir) {
        FrameView.remember(camera, partialTicks);
    }

    @Inject(
        method = "renderEntities",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/RenderHelper;enableStandardItemLighting()V",
            ordinal = 1))
    private void pepesmending$restoreView(Entity renderViewEntity, ICamera camera, float partialTicks,
        CallbackInfo ci) {
        FrameView.restore();
    }

}
