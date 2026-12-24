package com.sumirelabs.pepesmending.mixin.mekceuaeupgrade;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import mekanism.common.security.ISecurityTile;
import mekanism.common.util.SecurityUtils;
import mekceuaeupgrade.common.config.AERecipeProfileManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;

/**
 * Applies the machine's own security setting (public, trusted or private) to the AE recipe settings. The add-on only
 * lets the owner change them, even on a public machine.
 */
@Mixin(value = AERecipeProfileManager.class, remap = false)
public abstract class AERecipeProfileManagerMixin {

    @Inject(method = "canEditConfiguration", at = @At("HEAD"), cancellable = true)
    private static void pepesmending$followMachineSecurity(TileEntity tile, EntityPlayer player,
        CallbackInfoReturnable<Boolean> cir) {
        if (player != null && tile instanceof ISecurityTile) cir.setReturnValue(SecurityUtils.canAccess(player, tile));
    }

}
