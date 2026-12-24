package com.sumirelabs.pepesmending.mixin.cofhcore;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import cofh.core.gui.container.ContainerCore;
import net.minecraft.inventory.Container;

/**
 * Fixes a crash when shift-clicking in the window of Thermal Expansion's Terrain Smasher and Acquisition Apparatus.
 * They have an inventory that the window doesn't show.
 */
@Mixin(ContainerCore.class)
public abstract class ContainerCoreMixin extends Container {

    /** The second number is the slot after the last one to try. */
    @ModifyVariable(method = "mergeItemStack", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private int pepesmending$stayInWindow(int end) {
        return Math.min(end, inventorySlots.size());
    }

}
