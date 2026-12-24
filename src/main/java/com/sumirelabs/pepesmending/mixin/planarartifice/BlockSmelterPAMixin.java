package com.sumirelabs.pepesmending.mixin.planarartifice;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import mod.emt.planarartifice.block.essentia.BlockSmelterPA;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;

/**
 * Drops the items in a smeltery when it is broken.
 * <p>
 * Taking out the last item restarts the smelting, which asks the block for the direction it faces. The block is already
 * gone at that point, so this throws and the items are lost.
 */
@Mixin(BlockSmelterPA.class)
public abstract class BlockSmelterPAMixin {

    @Redirect(
        method = "breakBlock",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraftforge/items/IItemHandler;extractItem(IIZ)Lnet/minecraft/item/ItemStack;",
            remap = false))
    private ItemStack pepesmending$takeQuietly(IItemHandler items, int slot, int amount, boolean simulate) {
        ItemStack stack = items.getStackInSlot(slot);
        ((IItemHandlerModifiable) items).setStackInSlot(slot, ItemStack.EMPTY);
        return stack;
    }

}
