package com.sumirelabs.pepesmending.mixin.ic2;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import ic2.core.uu.RecipeResolver;
import net.minecraft.item.ItemStack;

/**
 * Fixes hundreds of "Invalid output size" warnings while IC2 calculates its UU values, which then ignore some recipes
 * of SlashBlade's blades.
 * <p>
 * IC2 does this in the background with the NBT of the recipes' real results and finds them by comparing it. If that NBT
 * changes in the meantime, it can't find them anymore. This gives IC2 its own copy.
 */
@Mixin(value = RecipeResolver.class, remap = false)
public abstract class RecipeResolverMixin {

    @ModifyArg(
        method = "getTransformations",
        at = @At(value = "INVOKE", target = "Lic2/core/uu/LeanItemStack;<init>(Lnet/minecraft/item/ItemStack;)V"))
    private ItemStack pepesmending$copyResult(ItemStack result) {
        return result.hasTagCompound() ? result.copy() : result;
    }

}
