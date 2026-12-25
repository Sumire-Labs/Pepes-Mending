package com.sumirelabs.pepesmending.mixin.loliasm;

import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.sumirelabs.pepesmending.minecraft.PackedFrames;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

/**
 * Frees over 100 MB on clients.
 * <p>
 * LoliASM drops the pixels of block and item textures once they are on the graphics card, but only those of plain
 * ones. Animated textures and those that mods make themselves kept every frame. This compresses them.
 */
@Pseudo
@Mixin(targets = "zone.rong.loliasm.client.sprite.FramesTextureData", remap = false)
public abstract class FramesTextureDataMixin {

    @ModifyExpressionValue(
        method = "lambda$registerEvictionListener$0",
        at = @At(
            value = "INVOKE",
            target = "Lzone/rong/loliasm/common/internal/mixins/TextureMapAccessor;getMapRegisteredSprites()Ljava/util/Map;"))
    private static Map<String, TextureAtlasSprite> pepesmending$packOthers(Map<String, TextureAtlasSprite> sprites) {
        PackedFrames.pack(sprites.values());
        return sprites;
    }

}
