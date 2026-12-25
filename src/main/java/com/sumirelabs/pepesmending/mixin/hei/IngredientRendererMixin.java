package com.sumirelabs.pepesmending.mixin.hei;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import mezz.jei.render.IngredientRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

/**
 * Makes turning pages and searching in the item list faster.
 * <p>
 * To tell animated items apart, HEI asks every texture for its number of frames. LoliASM throws the pixels of textures
 * that stand still away and reads and decodes the image file again just to answer that. Such a texture has one frame.
 */
@Mixin(value = IngredientRenderer.class, remap = false)
public abstract class IngredientRendererMixin {

    /** JEI and older versions of HEI do not look for animated items. */
    @WrapOperation(
        method = { "isAnimated(Ljava/lang/Object;)Z", "hasAnimatedSprite" },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;getFrameCount()I",
            remap = true),
        require = 0)
    private static int pepesmending$countFrames(TextureAtlasSprite sprite, Operation<Integer> original) {
        boolean still = sprite.getClass() == TextureAtlasSprite.class && !sprite.hasAnimationMetadata();
        return still ? 1 : original.call(sprite);
    }

}
