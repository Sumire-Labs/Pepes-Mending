package com.sumirelabs.pepesmending.mixin.modernfont;

import java.awt.image.BufferedImage;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sumirelabs.pepesmending.modernfont.ChangedRows;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureUtil;

/**
 * Fixes a short freeze when letters show up for the first time, which happens all the time with Japanese text.
 * <p>
 * For every new letter, all 4 million pixels of the font's texture were converted and sent to the graphics card. Now it
 * is only the rows with the new letters.
 */
@Pseudo
@Mixin(targets = "com.aoyama.modernfont.font.renderer.GlyphAtlasTexture", remap = false)
public abstract class GlyphAtlasTextureMixin {

    @Shadow private DynamicTexture dynamicTexture;

    @WrapOperation(
        method = "copyAtlasToTexture",
        at = @At(value = "INVOKE", target = "Ljava/awt/image/BufferedImage;getRGB(IIII[III)[I"))
    private int[] pepesmending$sendNewLetters(BufferedImage atlas, int x, int y, int width, int height, int[] all,
        int offset, int rowLength, Operation<int[]> original) {
        int first = ChangedRows.first();
        int rows = ChangedRows.count();
        int[] pixels = original.call(atlas, 0, first, width, rows, new int[width * rows], 0, width);
        GlStateManager.bindTexture(dynamicTexture.getGlTextureId());
        TextureUtil.uploadTextureMipmap(new int[][] { pixels }, width, rows, 0, first, false, false);
        return all;
    }

    @WrapWithCondition(
        method = "updateTexture",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/texture/DynamicTexture;updateDynamicTexture()V",
            remap = true))
    private boolean pepesmending$dontSendAll(DynamicTexture texture) {
        return false;
    }

}
