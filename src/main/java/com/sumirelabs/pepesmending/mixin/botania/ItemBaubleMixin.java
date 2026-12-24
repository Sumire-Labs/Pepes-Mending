package com.sumirelabs.pepesmending.mixin.botania;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.entity.player.EntityPlayer;
import vazkii.botania.common.item.equipment.bauble.ItemBauble;

/**
 * Fixes equipping baubles by right-clicking on dedicated servers.
 * <p>
 * Baubles that can be switched off with a sneak-click ask whether the Shift key is held down. Only the client knows.
 */
@Mixin(ItemBauble.class)
public abstract class ItemBaubleMixin {

    @Redirect(
        method = "onItemRightClick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiScreen;isShiftKeyDown()Z"))
    private boolean pepesmending$checkSneaking(@Local(argsOnly = true) EntityPlayer player) {
        return player.isSneaking();
    }

}
