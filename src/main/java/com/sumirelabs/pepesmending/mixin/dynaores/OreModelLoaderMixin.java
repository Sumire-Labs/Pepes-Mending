package com.sumirelabs.pepesmending.mixin.dynaores;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.sumirelabs.pepesmending.dynaores.LateOres;

import net.smileycorp.dynaores.client.OreModelLoader;

/** Loads the textures of late ores with all others. See {@link ClientProxyMixin}. */
@Mixin(value = OreModelLoader.class, remap = false)
public abstract class OreModelLoaderMixin {

    @ModifyExpressionValue(
        method = "stitchTextures",
        at = @At(
            value = "INVOKE",
            target = "Lnet/smileycorp/dynaores/common/data/OreHandler;getOreNames()Ljava/util/Collection;"))
    private Collection<String> pepesmending$addLateOres(Collection<String> names) {
        Set<String> all = new HashSet<>(names);
        all.addAll(LateOres.get());
        return all;
    }

}
