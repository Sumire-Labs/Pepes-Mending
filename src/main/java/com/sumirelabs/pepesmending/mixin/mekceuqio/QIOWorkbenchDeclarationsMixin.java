package com.sumirelabs.pepesmending.mixin.mekceuqio;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

import mekanism.qioprocessing.common.planning.QIOWorkbenchDeclarations;
import mekanism.qioprocessing.common.recipe.RecipeIngredient;

/**
 * Builds the choices of each ingredient once instead of once per recipe slot.
 * <p>
 * At startup the QIO workbench freezes every item that fits into every slot of every crafting recipe, with NBT copies
 * and two SHA-256 hashes for each. Most slots repeat the same few thousand ingredients. The recipe catalog already
 * shares those, and the choices never change, so slots can share them too.
 */
@Mixin(value = QIOWorkbenchDeclarations.class, remap = false)
public abstract class QIOWorkbenchDeclarationsMixin {

    @WrapOperation(
        method = "fromRecipeCatalog",
        at = @At(
            value = "INVOKE",
            target = "Lmekanism/qioprocessing/common/planning/QIOWorkbenchDeclarations;choices(Lmekanism/qioprocessing/common/recipe/RecipeIngredient;)Ljava/util/List;"),
        require = 2)
    private static List<QIOWorkbenchDeclarations.Choice> pepesmending$shareChoices(RecipeIngredient ingredient,
        Operation<List<QIOWorkbenchDeclarations.Choice>> original,
        @Share("choices") LocalRef<Map<RecipeIngredient, List<QIOWorkbenchDeclarations.Choice>>> shared) {
        Map<RecipeIngredient, List<QIOWorkbenchDeclarations.Choice>> known = shared.get();
        if (known == null) shared.set(known = new IdentityHashMap<>());
        return known.computeIfAbsent(ingredient, original::call);
    }

}
