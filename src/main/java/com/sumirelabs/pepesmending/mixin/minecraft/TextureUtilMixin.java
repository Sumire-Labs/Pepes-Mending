package com.sumirelabs.pepesmending.mixin.minecraft;

import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.client.renderer.texture.TextureUtil;

/**
 * Speeds up loading textures outside the atlas, such as those of windows and effects.
 * <p>
 * Java converts the color of every pixel on its own. This puts the colors of the usual kinds of images together itself.
 */
@Mixin(TextureUtil.class)
public abstract class TextureUtilMixin {

    @WrapOperation(
        method = "uploadTextureImageSubImpl",
        at = @At(value = "INVOKE", target = "Ljava/awt/image/BufferedImage;getRGB(IIII[III)[I", remap = false))
    private static int[] pepesmending$copyPixels(BufferedImage image, int x, int y, int width, int height, int[] pixels,
        int offset, int scanSize, Operation<int[]> original) {
        int type = image.getType();
        ColorModel colors = image.getColorModel();
        boolean indexed = type == BufferedImage.TYPE_BYTE_INDEXED;
        boolean direct = (type == BufferedImage.TYPE_3BYTE_BGR || type == BufferedImage.TYPE_4BYTE_ABGR)
            && colors.getColorSpace().isCS_sRGB();
        if (!indexed && !direct) return original.call(image, x, y, width, height, pixels, offset, scanSize);

        // One byte for each pixel, or red, green, blue and, if the image has it, alpha.
        byte[] bytes = (byte[]) image.getRaster().getDataElements(x, y, width, height, null);
        int[] palette = indexed ? pepesmending$readPalette(colors) : null;
        boolean alpha = colors.hasAlpha();
        int in = 0;
        for (int row = 0; row < height; row++) {
            int out = offset + row * scanSize;
            for (int end = out + width; out < end; out++) {
                pixels[out] = indexed ? palette[bytes[in++] & 255]
                    : (bytes[in++] & 255) << 16 | (bytes[in++] & 255) << 8
                        | bytes[in++] & 255
                        | (alpha ? bytes[in++] << 24 : 0xFF000000);
            }
        }
        return pixels;
    }

    @Unique
    private static int[] pepesmending$readPalette(ColorModel colors) {
        int[] palette = new int[256];
        for (int i = 0; i < palette.length; i++) palette[i] = colors.getRGB(i);
        return palette;
    }

}
