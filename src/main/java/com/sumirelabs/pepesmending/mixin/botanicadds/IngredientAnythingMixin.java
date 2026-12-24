package com.sumirelabs.pepesmending.mixin.botanicadds;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import tk.zeitheron.botanicadds.recipes.IngredientAnything;

/**
 * Shows a few example items for the "any item" ingredient of the mana tesseract instead of every item in the game.
 * <p>
 * Recipe viewers process the whole list each time the page opens. Crafting does not use this list and still accepts
 * any item.
 */
@Mixin(value = IngredientAnything.class, remap = false)
public abstract class IngredientAnythingMixin {

    @Inject(method = "index", at = @At("HEAD"), cancellable = true)
    private static void pepesmending$showExamplesOnly(CallbackInfoReturnable<NonNullList<ItemStack>> cir) {
        cir.setReturnValue(
            NonNullList.from(
                ItemStack.EMPTY,
                new ItemStack(Items.DIAMOND),
                new ItemStack(Items.REDSTONE),
                new ItemStack(Items.ENDER_PEARL),
                new ItemStack(Items.APPLE),
                new ItemStack(Blocks.STONE),
                new ItemStack(Blocks.PLANKS)));
    }

}
