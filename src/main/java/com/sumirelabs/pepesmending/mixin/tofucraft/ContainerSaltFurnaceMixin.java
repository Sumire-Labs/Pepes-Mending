package com.sumirelabs.pepesmending.mixin.tofucraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import cn.mcmod.tofucraft.inventory.ContainerSaltFurnace;
import net.minecraft.item.ItemStack;

/** Fixes a crash when shift-clicking an empty slot of the salt furnace. */
@Mixin(ContainerSaltFurnace.class)
public abstract class ContainerSaltFurnaceMixin {

    @ModifyReturnValue(method = "transferStackInSlot", at = @At("RETURN"))
    private ItemStack pepesmending$neverNull(ItemStack moved) {
        return moved == null ? ItemStack.EMPTY : moved;
    }

}
