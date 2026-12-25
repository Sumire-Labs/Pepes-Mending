package com.sumirelabs.pepesmending.mixin.opencomputers;

import java.util.HashSet;
import java.util.List;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.util.EnumFacing;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import li.cil.oc.server.component.traits.InventoryWorldControl;

/**
 * Fixes robots and drones reporting that they sucked up nothing after they took items from the ground.
 * <p>
 * The cause is the one of {@link EarlyResultMixin}, but in an interface, where that patch can't be used. This one
 * counts the items on the ground before and after.
 */
@Pseudo
@Mixin(targets = { "li.cil.oc.server.component.Drone", "li.cil.oc.server.component.Robot" }, remap = false)
public abstract class SuckResultMixin {

    @WrapMethod(method = "suckFromItems")
    private int pepesmending$countTakenItems(EnumFacing side, Operation<Integer> original) {
        List<EntityItem> items = ((InventoryWorldControl) this).suckableItems(side);
        int before = pepesmending$count(items);
        original.call(side);
        return before - pepesmending$count(items);
    }

    /** Drones find an item on the border of two blocks twice. */
    @Unique
    private static int pepesmending$count(List<EntityItem> items) {
        int count = 0;
        for (EntityItem item : new HashSet<>(items)) if (!item.isDead) count += item.getItem()
            .getCount();
        return count;
    }

}
