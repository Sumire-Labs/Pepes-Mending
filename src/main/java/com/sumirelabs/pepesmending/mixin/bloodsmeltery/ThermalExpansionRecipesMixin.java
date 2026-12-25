package com.sumirelabs.pepesmending.mixin.bloodsmeltery;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.sumirelabs.pepesmending.bloodsmeltery.WillBucket;

import net.minecraft.item.crafting.Ingredient;

/**
 * Fixes the recipes of demon will from a bucket and cryotheum dust. They also took buckets of other fluids, because a
 * normal ingredient does not look at the fluid, and always made raw will, because its recipe comes first.
 */
@Pseudo
@Mixin(targets = "net.smileycorp.bloodsmeltery.integration.thermal.ThermalExpansionRecipes", remap = false)
public abstract class ThermalExpansionRecipesMixin {

    @ModifyExpressionValue(
        method = "loadRecipes",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/item/crafting/Ingredient;fromStacks([Lnet/minecraft/item/ItemStack;)Lnet/minecraft/item/crafting/Ingredient;",
            ordinal = 0,
            remap = true))
    private static Ingredient pepesmending$compareFluid(Ingredient bucket) {
        return bucket == Ingredient.EMPTY ? bucket : new WillBucket(bucket.getMatchingStacks()[0]);
    }

}
