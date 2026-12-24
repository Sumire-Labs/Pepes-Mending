package com.sumirelabs.pepesmending.mixin.vintagefix;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.resources.IResourceManager;

/**
 * Frees the pixels of a texture once they are on the graphics card.
 * <p>
 * When resources are reloaded, VintageFix reads the textures on other threads and keeps the pixels in a field until the
 * main thread uploads them. It never clears that field, so every texture stays in memory a second time.
 */
@Mixin(SimpleTexture.class)
public abstract class SimpleTextureMixin {

    /**
     * VintageFix's own field. Mixin merges fields of the same name and type, while a shadow would not find it, because
     * VintageFix adds it with a Mixin too.
     */
    private int[][] imageData;

    @WrapMethod(method = "loadTexture")
    private void pepesmending$freePixels(IResourceManager resourceManager, Operation<Void> original) {
        try {
            original.call(resourceManager);
        } finally {
            imageData = null;
        }
    }

}
