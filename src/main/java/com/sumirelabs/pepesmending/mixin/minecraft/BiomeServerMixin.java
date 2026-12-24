package com.sumirelabs.pepesmending.mixin.minecraft;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import net.minecraft.world.biome.Biome;

/**
 * Gives dedicated servers {@code getBiomeName}, see {@link EntityServerMixin}. Cyclic's {@code /ping} and Mekanism CEu
 * CloudWorks use it.
 */
@Mixin(Biome.class)
public abstract class BiomeServerMixin {

    @Shadow @Final private String biomeName;

    @Unique(silent = true)
    public final String func_185359_l() {
        return biomeName;
    }

}
