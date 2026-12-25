package com.sumirelabs.pepesmending.mixin.loliasm;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.sumirelabs.pepesmending.minecraft.PackedFrames;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

/** Lets {@link PackedFrames} replace the frames of sprites whose class overrides the methods for that. */
@Mixin(TextureAtlasSprite.class)
public interface TextureAtlasSpriteAccessor {

    @Accessor("framesTextureData")
    List<int[][]> pepesmending$getFrames();

    @Accessor("framesTextureData")
    void pepesmending$setFrames(List<int[][]> frames);

}
