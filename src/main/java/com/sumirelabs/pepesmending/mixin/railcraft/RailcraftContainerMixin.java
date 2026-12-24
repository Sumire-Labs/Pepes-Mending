package com.sumirelabs.pepesmending.mixin.railcraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import mods.railcraft.common.gui.containers.RailcraftContainer;
import net.minecraft.entity.player.InventoryPlayer;

/**
 * Fixes a crash when opening the windows of the Redstone Flux Loader and Unloader. They have no place for the player's
 * items, but Railcraft adds the slots anyway.
 */
@Mixin(value = RailcraftContainer.class, remap = false)
public abstract class RailcraftContainerMixin {

    @Inject(
        method = "addPlayerSlots(Lnet/minecraft/entity/player/InventoryPlayer;I)V",
        at = @At("HEAD"),
        cancellable = true)
    private void pepesmending$needPlayer(InventoryPlayer player, int height, CallbackInfo ci) {
        if (player == null) ci.cancel();
    }

}
