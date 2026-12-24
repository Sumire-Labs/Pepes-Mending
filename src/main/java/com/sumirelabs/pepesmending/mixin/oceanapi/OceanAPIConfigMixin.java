package com.sumirelabs.pepesmending.mixin.oceanapi;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import git.jbredwards.ocean_api.mod.OceanAPIConfig;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/**
 * Keeps the water color lookup from throwing for biomes that are not registered.
 * <p>
 * Galacticraft registers a few placeholder biomes and passes calls on to the real ones, which it never registers.
 * Forge refuses to look up the types of those. They have none, so skipping the lookup gives the right answer.
 */
@Mixin(value = OceanAPIConfig.class, remap = false)
public abstract class OceanAPIConfigMixin {

    @WrapOperation(
        method = "getWaterColor",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraftforge/common/BiomeDictionary;hasType(Lnet/minecraft/world/biome/Biome;Lnet/minecraftforge/common/BiomeDictionary$Type;)Z"))
    private static boolean pepesmending$skipUnregisteredBiome(Biome biome, BiomeDictionary.Type type,
        Operation<Boolean> original) {
        return ForgeRegistries.BIOMES.containsValue(biome) && original.call(biome, type);
    }

}
