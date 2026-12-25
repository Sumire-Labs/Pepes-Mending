package com.sumirelabs.pepesmending.bloodsmeltery;

import net.minecraft.item.ItemStack;
import net.minecraftforge.common.crafting.IngredientNBT;

/** Accepts only a bucket with the same fluid. */
public final class WillBucket extends IngredientNBT {

    public WillBucket(ItemStack bucket) {
        super(bucket);
    }

}
