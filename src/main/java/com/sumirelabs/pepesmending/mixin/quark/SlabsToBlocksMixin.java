package com.sumirelabs.pepesmending.mixin.quark;

import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.common.crafting.IShapedRecipe;

import vazkii.arl.recipe.MultiRecipe;
import vazkii.arl.recipe.RecipeHandler;
import vazkii.quark.tweaks.feature.SlabsToBlocks;

/**
 * Fixes blocks that are crafted from two slabs, such as Chiseled Sandstone and Purpur Pillars, turning into the block
 * of the slabs instead.
 * <p>
 * Quark turns two slabs back into their block no matter how they are placed. If two slabs on top of each other already
 * make something else, they now have to be side by side, and the other way round.
 */
@Mixin(value = SlabsToBlocks.class, remap = false)
public abstract class SlabsToBlocksMixin {

    /** All recipes that take two items in a certain position. */
    @Unique
    private final List<IShapedRecipe> pepesmending$pairs = new ArrayList<>();

    @Inject(method = "postInit", at = @At("HEAD"))
    private void pepesmending$findPairs(CallbackInfo ci) {
        pepesmending$pairs.clear();
        for (IRecipe recipe : CraftingManager.REGISTRY) {
            if (recipe instanceof IShapedRecipe shaped && shaped.getRecipeWidth() * shaped.getRecipeHeight() == 2)
                pepesmending$pairs.add(shaped);
        }
    }

    @WrapOperation(
        method = "postInit",
        at = @At(
            value = "INVOKE",
            target = "Lvazkii/arl/recipe/RecipeHandler;addShapelessRecipe(Lvazkii/arl/recipe/MultiRecipe;Lnet/minecraft/item/ItemStack;[Ljava/lang/Object;)V"))
    private void pepesmending$leaveOtherRecipes(MultiRecipe recipes, ItemStack block, Object[] slabs,
        Operation<Void> original) {
        ItemStack slab = (ItemStack) slabs[0];
        boolean stacked = pepesmending$isTaken(slab, block, 1);
        boolean sideBySide = pepesmending$isTaken(slab, block, 2);
        if (stacked == sideBySide) {
            original.call(recipes, block, slabs);
        } else if (stacked) {
            RecipeHandler.addShapedRecipe(recipes, block, "SS", 'S', slab);
        } else {
            RecipeHandler.addShapedRecipe(recipes, block, "S", "S", 'S', slab);
        }
    }

    @Unique
    private boolean pepesmending$isTaken(ItemStack slab, ItemStack block, int width) {
        for (IShapedRecipe recipe : pepesmending$pairs) {
            if (recipe.getRecipeWidth() == width && !recipe.getRecipeOutput()
                .isItemEqual(block)
                && recipe.getIngredients()
                    .stream()
                    .allMatch(ingredient -> ingredient.apply(slab)))
                return true;
        }
        return false;
    }

}
