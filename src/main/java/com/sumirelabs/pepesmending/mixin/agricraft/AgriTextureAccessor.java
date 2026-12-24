package com.sumirelabs.pepesmending.mixin.agricraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.agricraft.agricore.plant.AgriTexture;

@Mixin(value = AgriTexture.class, remap = false)
public interface AgriTextureAccessor {

    @Accessor("seed_texture")
    String pepesmending$getSeedTexture();

    @Accessor("seed_texture")
    void pepesmending$setSeedTexture(String texture);

    /** The array itself. {@link AgriTexture#getPlantTextures()} returns a copy. */
    @Accessor("plant_textures")
    String[] pepesmending$getPlantTextures();

}
