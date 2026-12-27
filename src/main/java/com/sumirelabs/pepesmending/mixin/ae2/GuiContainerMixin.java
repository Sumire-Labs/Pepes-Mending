package com.sumirelabs.pepesmending.mixin.ae2;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.sumirelabs.pepesmending.ae2.SingleItemSlot;

/** Lets Minecraft see the single item that AE2 prepared for it, see {@link AppEngSlotMixin}. */
@Mixin(GuiContainer.class)
public abstract class GuiContainerMixin {

    @Inject(
        method = "drawSlot",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/inventory/Slot;getStack()Lnet/minecraft/item/ItemStack;",
            ordinal = 0))
    private void pepesmending$hideCount(Slot slot, CallbackInfo ci) {
        if (slot instanceof SingleItemSlot single) single.pepesmending$pretendAgain();
    }

}
