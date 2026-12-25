package com.sumirelabs.pepesmending.mixin.ae2wut;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.circulation.ae2wut.recipes.DynamicUniversalRecipe;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

/**
 * Fixes an error when adding a terminal to an empty Wireless Universal Terminal, such as one from {@code /give}. The
 * recipe only reads the list of terminals if there is one, but always extends it. Minecraft returns an empty list for a
 * missing one, so this always reads it.
 */
@Mixin(DynamicUniversalRecipe.class)
public abstract class DynamicUniversalRecipeMixin {

    @ModifyExpressionValue(
        method = "getCraftingResult",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/NBTTagCompound;hasKey(Ljava/lang/String;I)Z"))
    private boolean pepesmending$readMissingList(boolean hasList) {
        return true;
    }

}
