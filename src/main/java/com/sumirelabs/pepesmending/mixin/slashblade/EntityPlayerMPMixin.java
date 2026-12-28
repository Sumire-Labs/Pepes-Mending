package com.sumirelabs.pepesmending.mixin.slashblade;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;

/**
 * Keeps a dropped or broken blade from staying in the player's hand.
 * <p>
 * The server keeps a copy of every stack it has sent and compares it with the inventory. While a blade is charged or
 * swung, SlashBlade replaces that copy with the held stack itself, so that changes of the blade don't interrupt the
 * player. A stack that becomes empty then looks as if the client already knew.
 */
@Mixin(EntityPlayerMP.class)
public abstract class EntityPlayerMPMixin {

    @Inject(
        method = "onUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/inventory/Container;detectAndSendChanges()V"))
    private void pepesmending$sendLostBlade(CallbackInfo ci) {
        EntityPlayerMP player = (EntityPlayerMP) (Object) this;
        NonNullList<ItemStack> sent = player.inventoryContainer.inventoryItemStacks;
        for (int slot = 36; slot < 45; slot++) { // hotbar
            ItemStack stack = sent.get(slot);
            if (stack == ItemStack.EMPTY || !stack.isEmpty()) continue;
            sent.set(slot, ItemStack.EMPTY);
            player.sendSlotContents(player.inventoryContainer, slot, ItemStack.EMPTY);
        }
    }

}
