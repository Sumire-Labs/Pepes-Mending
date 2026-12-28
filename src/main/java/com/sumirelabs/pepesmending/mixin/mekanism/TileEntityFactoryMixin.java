package com.sumirelabs.pepesmending.mixin.mekanism;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.sumirelabs.pepesmending.mekanism.SortingFactory;

import mekanism.common.recipe.machines.MachineRecipe;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.ItemHandlerHelper;

/** Used by {@link ItemGroupPortMixin}. */
@Mixin(targets = "mekanism.common.tile.factory.TileEntityFactory", remap = false)
public abstract class TileEntityFactoryMixin implements SortingFactory {

    @Shadow
    private MachineRecipe<?, ?, ?> findRecipeForInput(ItemStack input, ItemStack extra) {
        throw new AssertionError();
    }

    @Shadow
    private int getNeededInput(MachineRecipe<?, ?, ?> recipe, ItemStack input) {
        throw new AssertionError();
    }

    @Shadow
    public abstract ItemStack getExtraStack();

    @Override
    public int pepesmending$getNeededInput(ItemStack item) {
        ItemStack full = ItemHandlerHelper.copyStackWithSize(item, item.getMaxStackSize());
        MachineRecipe<?, ?, ?> recipe = findRecipeForInput(full, getExtraStack());
        return recipe == null ? 1 : Math.max(1, getNeededInput(recipe, full));
    }

}
