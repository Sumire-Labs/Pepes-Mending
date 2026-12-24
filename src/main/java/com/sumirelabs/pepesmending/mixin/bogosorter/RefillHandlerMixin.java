package com.sumirelabs.pepesmending.mixin.bogosorter;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.cleanroommc.bogosorter.common.refill.RefillHandler;

import mods.flammpfeil.slashblade.item.ItemSlashBlade;

/**
 * Keeps the auto refill away from SlashBlade's blades, which it multiplied or deleted.
 * <p>
 * During an attack SlashBlade remembers the held blade and puts it back in the player's hand at the end, so a spare that
 * was moved there is lost. SlashBlade also sets the stack size to 2 while it damages a blade that survives breaking. The
 * refill copied that stack to where the spare had been, which left one blade more than before.
 * <p>
 * Every refill asks this method first, both for worn out and for destroyed items.
 */
@Mixin(value = RefillHandler.class, remap = false)
public abstract class RefillHandlerMixin {

    @Inject(
        method = "shouldHandleRefill(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/item/ItemStack;Z)Z",
        at = @At("HEAD"),
        cancellable = true)
    private static void pepesmending$skipBlades(EntityPlayer player, ItemStack brokenItem, boolean allowClient,
        CallbackInfoReturnable<Boolean> cir) {
        if (brokenItem.getItem() instanceof ItemSlashBlade) cir.setReturnValue(false);
    }

}
