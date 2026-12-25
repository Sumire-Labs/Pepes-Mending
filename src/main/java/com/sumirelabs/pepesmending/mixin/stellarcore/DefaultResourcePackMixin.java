package com.sumirelabs.pepesmending.mixin.stellarcore;

import java.io.InputStream;

import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.client.resources.DefaultResourcePack;
import net.minecraft.util.ResourceLocation;

/**
 * Speeds up looking for missing textures, making every launch and resource reload faster.
 * <p>
 * StellarCore's {@code ResourceExistStateCache} has a list of all files. When a file is not in it, StellarCore still
 * searches all mods for it once, which happens for tens of thousands of names.
 */
@Mixin(value = DefaultResourcePack.class, priority = 1500)
public abstract class DefaultResourcePackMixin {

    /** Not required, because the method is missing when the option is off. */
    @Dynamic("Added by StellarCore")
    @WrapOperation(
        method = "stellar_core$probeResourceExists",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/resources/DefaultResourcePack;getResourceStream(Lnet/minecraft/util/ResourceLocation;)Ljava/io/InputStream;"),
        require = 0)
    private InputStream pepesmending$trustList(DefaultResourcePack pack, ResourceLocation location,
        Operation<InputStream> original, @Local Boolean listed) {
        // Null while the list is not ready.
        return Boolean.FALSE.equals(listed) ? null : original.call(pack, location);
    }

}
