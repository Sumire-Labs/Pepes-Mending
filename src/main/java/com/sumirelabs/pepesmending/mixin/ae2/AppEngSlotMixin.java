package com.sumirelabs.pepesmending.mixin.ae2;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.sumirelabs.pepesmending.ae2.SingleItemSlot;

import appeng.container.slot.AppEngSlot;

/**
 * Keeps counts from being drawn twice. AE2 draws its own small count, so before it lets Minecraft draw a slot, the slot
 * pretends to hold a single item. It only does so for the first look into it, which Arcane Archives takes away to see
 * if the item should be highlighted. Minecraft then draws its count too. {@link GuiContainerMixin} calls this.
 */
@Mixin(value = AppEngSlot.class, remap = false)
public abstract class AppEngSlotMixin implements SingleItemSlot {

    @Unique
    private boolean pepesmending$aboutToBeDrawn;

    @Shadow
    public abstract void setDisplay(boolean display);

    @Shadow
    public abstract void setReturnAsSingleStack(boolean single);

    /** AE2 only switches this on right before a slot is drawn. */
    @Inject(method = "setReturnAsSingleStack", at = @At("HEAD"))
    private void pepesmending$remember(boolean single, CallbackInfo ci) {
        if (single) pepesmending$aboutToBeDrawn = true;
    }

    @Override
    public void pepesmending$pretendAgain() {
        if (!pepesmending$aboutToBeDrawn) return;
        setDisplay(true);
        setReturnAsSingleStack(true);
        pepesmending$aboutToBeDrawn = false;
    }

}
