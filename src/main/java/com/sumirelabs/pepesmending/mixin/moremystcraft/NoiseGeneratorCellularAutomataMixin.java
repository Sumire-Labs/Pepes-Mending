package com.sumirelabs.pepesmending.mixin.moremystcraft;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;

/**
 * Speeds up shaping the islands of an age, which also happens twice at startup.
 * <p>
 * The search for thin strips of land compares arrays by identity, so it never finds one and only empties its list of
 * cells, slowly. An empty list ends it at once. Don't repair the search, because that would change the islands.
 */
@Pseudo
@Mixin(targets = "thefloydman.moremystcraft.world.gen.NoiseGeneratorCellularAutomata", remap = false)
public abstract class NoiseGeneratorCellularAutomataMixin {

    @WrapWithCondition(
        method = "<init>",
        at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z"))
    private boolean pepesmending$skipSearch(List<?> cells, Object cell) {
        return false;
    }

}
