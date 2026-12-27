package com.sumirelabs.pepesmending.mixin.celeritas;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.sugar.Local;
import com.sumirelabs.pepesmending.minecraft.FrameView;

import net.minecraft.tileentity.TileEntity;

/** Keeps a machine from shifting the contents of the pipes and machines drawn after it, see {@link FrameView}. */
@Pseudo
@Mixin(targets = "org.taumc.celeritas.impl.render.terrain.CeleritasWorldRenderer", remap = false)
public abstract class CeleritasWorldRendererMixin {

    @Inject(
        method = "renderBlockEntityList",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/tileentity/TileEntityRendererDispatcher;render(Lnet/minecraft/tileentity/TileEntity;FI)V",
            remap = true))
    private void pepesmending$restoreView(CallbackInfo ci, @Local TileEntity block) {
        FrameView.beforeBlock(block);
    }

}
