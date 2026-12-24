package com.sumirelabs.pepesmending.mixin.agricraft;

import java.util.Locale;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.agricraft.agricore.plant.AgriPlant;
import com.agricraft.agricore.registry.AgriPlants;

/**
 * Points Ars Magica 2's plants at textures that exist.
 * <p>
 * AgriCraft's own files for these plants still use the old names, such as {@code seedAum}, but its textures are now
 * called {@code seed_aum}. Ars Magica 2 has it the other way round, so its files don't fill the gap either.
 * <p>
 * Every plant passes through here, whether it was read from the config folder or sent by a server.
 */
@Mixin(value = AgriPlants.class, remap = false)
public abstract class AgriPlantsMixin {

    @Inject(method = "addPlant", at = @At("HEAD"))
    private void pepesmending$fixTextureNames(AgriPlant plant, CallbackInfoReturnable<Boolean> cir) {
        if (!plant.getId().startsWith("arsmagica2:")) return;
        AgriTextureAccessor texture = (AgriTextureAccessor) plant.getTexture();
        texture.pepesmending$setSeedTexture(pepesmending$toSnakeCase(texture.pepesmending$getSeedTexture()));
        String[] stages = texture.pepesmending$getPlantTextures();
        for (int i = 0; i < stages.length; i++) {
            stages[i] = pepesmending$toSnakeCase(stages[i]);
        }
    }

    /** Turns {@code agricraft:blocks/cropDesertNova1} into {@code agricraft:blocks/crop_desert_nova1}. */
    @Unique
    private static String pepesmending$toSnakeCase(String name) {
        if (!name.startsWith("agricraft:")) return name;
        return name.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase(Locale.ROOT);
    }

}
