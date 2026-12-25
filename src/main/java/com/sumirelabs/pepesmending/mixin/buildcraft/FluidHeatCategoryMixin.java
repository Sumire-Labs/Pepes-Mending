package com.sumirelabs.pepesmending.mixin.buildcraft;

import java.util.Collections;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/**
 * Fixes the JEI/HEI recipes for heating water and cooling lava, which were missing. They have no resulting fluid, but
 * the pages always take the first one. This leaves the slot of the result empty.
 */
@Pseudo
@Mixin(
    targets = { "buildcraft.compat.module.jei.factory.CategoryCoolable",
        "buildcraft.compat.module.jei.factory.CategoryHeatable" },
    remap = false)
public abstract class FluidHeatCategoryMixin {

    /** The star also matches the bridge method that javac adds, which doesn't call {@link List#get}. */
    @WrapOperation(
        method = "setRecipe*",
        at = @At(value = "INVOKE", target = "Ljava/util/List;get(I)Ljava/lang/Object;", ordinal = 1))
    private Object pepesmending$allowNoResult(List<?> results, int index, Operation<Object> original) {
        return results.isEmpty() ? Collections.emptyList() : original.call(results, index);
    }

}
