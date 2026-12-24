package com.sumirelabs.pepesmending.mixin.randomthings;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import lumien.randomthings.tileentity.TileEntityGlobalChatDetector;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;

/**
 * Fixes chat messages that never arrive.
 * <p>
 * Quantum Things asks every Global Chat Detector about a message, including ones that aren't part of a world. Those
 * throw, which also cancels the message.
 */
@Mixin(value = TileEntityGlobalChatDetector.class, remap = false)
public abstract class TileEntityGlobalChatDetectorMixin extends TileEntity {

    @Inject(method = "checkMessage", at = @At("HEAD"), cancellable = true)
    private void pepesmending$needWorld(EntityPlayerMP player, String message, CallbackInfoReturnable<Boolean> cir) {
        if (!hasWorld()) cir.setReturnValue(false);
    }

}
