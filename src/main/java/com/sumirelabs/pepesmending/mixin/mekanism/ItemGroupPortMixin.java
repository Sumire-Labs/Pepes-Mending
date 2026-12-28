package com.sumirelabs.pepesmending.mixin.mekanism;

import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.sumirelabs.pepesmending.mekanism.SortingFactory;

import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.inventory.IInventorySlot;
import mekanism.api.processing.MachineResourceStack;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.ItemHandlerHelper;

/**
 * Keeps the items from the AE Crafting Upgrade and QIO Processing together in factories that have sorting turned off.
 * <p>
 * They always came evenly spread over all slots. With sorting turned on, the factory then puts them into amounts that
 * its recipe can use. With sorting turned off, 4 ingots for a recipe that needs 4 stayed as 1 ingot in each of 4 slots,
 * and the factory never started.
 */
@Mixin(targets = "mekanism.api.processing.MachinePort$ItemGroupPort", remap = false)
public abstract class ItemGroupPortMixin implements SortingFactory.Port {

    @Shadow
    @Final
    private List<IInventorySlot> slots;

    @Unique
    private SortingFactory pepesmending$factory;

    @Override
    public void pepesmending$setFactory(SortingFactory factory) {
        pepesmending$factory = factory;
    }

    @WrapMethod(method = "insert(Lmekanism/api/processing/MachineResourceStack;Lmekanism/api/Action;)Z")
    private boolean pepesmending$keepTogether(MachineResourceStack stack, Action action, Operation<Boolean> original) {
        if (pepesmending$factory == null || pepesmending$factory.isSorting()
            || stack == null
            || stack.amount() > Integer.MAX_VALUE) {
            return original.call(stack, action);
        }
        ItemStack item = stack.itemStack();
        if (item.isEmpty()) return original.call(stack, action);
        return pepesmending$fillInOrder(item, (int) stack.amount(), action);
    }

    /** Fills slots that already have the item first, then the empty ones from left to right. */
    @Unique
    private boolean pepesmending$fillInOrder(ItemStack item, int amount, Action action) {
        List<IInventorySlot> targets = new ArrayList<>();
        for (IInventorySlot slot : slots) {
            if (!slot.isEmpty() && ItemHandlerHelper.canItemStacksStack(slot.getStack(), item)) targets.add(slot);
        }
        for (IInventorySlot slot : slots) {
            if (slot.isEmpty()) targets.add(slot);
        }

        int[] room = new int[targets.size()];
        int[] added = new int[targets.size()];
        int left = amount;
        int needed = 0;
        for (int i = 0; i < room.length && left > 0; i++) {
            IInventorySlot slot = targets.get(i);
            ItemStack rest = ItemHandlerHelper.copyStackWithSize(item, left);
            room[i] = slot.insertItemCount(rest, Action.SIMULATE, AutomationType.INTERNAL);
            added[i] = room[i];
            if (room[i] < left) {
                // The rest goes into the next slot, so don't cut the items for one recipe in two.
                if (needed == 0) needed = pepesmending$factory.pepesmending$getNeededInput(item);
                added[i] = Math.max(0, room[i] - (slot.getCount() + room[i]) % needed);
            }
            left -= added[i];
        }
        for (int i = 0; i < room.length && left > 0; i++) {
            int extra = Math.min(left, room[i] - added[i]);
            added[i] += extra;
            left -= extra;
        }
        if (left > 0) return false;
        if (action.simulate()) return true;

        for (int i = 0; i < added.length; i++) {
            if (added[i] == 0) continue;
            ItemStack part = ItemHandlerHelper.copyStackWithSize(item, added[i]);
            // Mekanism then puts back what the slots had before.
            if (targets.get(i).insertItemCount(part, action, AutomationType.INTERNAL) != added[i]) return false;
        }
        return true;
    }

}
