package com.sumirelabs.pepesmending.mixin.opencomputers;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import li.cil.oc.common.tileentity.Assembler;

/**
 * Fixes assemblers starting although a part doesn't fit into the case, for example after the case was swapped.
 * <p>
 * The cause is the one of {@link EarlyResultMixin}, but more happens after the lost result, so the parts are checked
 * before.
 */
@Mixin(value = Assembler.class, remap = false)
public abstract class AssemblerMixin {

    @WrapMethod(method = "start(Z)Z")
    private boolean pepesmending$checkParts(boolean finishImmediately, Operation<Boolean> original) {
        IInventory assembler = (IInventory) this;
        for (int slot = 0; slot < assembler.getSizeInventory(); slot++) {
            ItemStack part = assembler.getStackInSlot(slot);
            if (!part.isEmpty() && !assembler.isItemValidForSlot(slot, part)) return false;
        }
        return original.call(finishImmediately);
    }

}
