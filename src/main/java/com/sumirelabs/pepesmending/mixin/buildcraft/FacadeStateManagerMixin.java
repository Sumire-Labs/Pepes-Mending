package com.sumirelabs.pepesmending.mixin.buildcraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;

/**
 * Frees about 90 MB on servers, and on clients until someone opens BuildCraft's guide book.
 * <p>
 * At startup, BuildCraft lists every facade twice as an item, for the recipe that turns them into hollow ones. Only the
 * guide book shows that recipe, and the recipe makes the lists itself if they are missing.
 */
@Pseudo
@Mixin(targets = "buildcraft.silicon.plug.FacadeStateManager", remap = false)
public abstract class FacadeStateManagerMixin {

    @WrapWithCondition(
        method = "init",
        at = @At(value = "INVOKE", target = "Lbuildcraft/silicon/recipe/FacadeSwapRecipe;genRecipes()V"))
    private static boolean pepesmending$listFacadesLater() {
        return false;
    }

}
