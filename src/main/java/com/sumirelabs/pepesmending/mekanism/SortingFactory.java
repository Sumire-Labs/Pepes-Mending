package com.sumirelabs.pepesmending.mekanism;

import net.minecraft.item.ItemStack;

/** A factory, for code that can't use Mekanism's class without the RF API. */
public interface SortingFactory {

    /** Already part of the factory. */
    boolean isSorting();

    /** How many of the item its recipe needs at once, or 1 if there is no recipe. */
    int pepesmending$getNeededInput(ItemStack item);

    /** The input slots of a factory. */
    interface Port {

        void pepesmending$setFactory(SortingFactory factory);

    }

}
