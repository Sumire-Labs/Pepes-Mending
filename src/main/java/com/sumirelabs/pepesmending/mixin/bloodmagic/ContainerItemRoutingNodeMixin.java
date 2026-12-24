package com.sumirelabs.pepesmending.mixin.bloodmagic;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import WayofTime.bloodmagic.tile.container.ContainerItemRoutingNode;
import net.minecraft.item.ItemStack;

/** Fixes a crash when shift-clicking a filter out of a routing node while the inventory is full. */
@Mixin(ContainerItemRoutingNode.class)
public abstract class ContainerItemRoutingNodeMixin {

    @ModifyReturnValue(method = "transferStackInSlot", at = @At("RETURN"))
    private ItemStack pepesmending$neverNull(ItemStack moved) {
        return moved == null ? ItemStack.EMPTY : moved;
    }

}
