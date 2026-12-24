package com.sumirelabs.pepesmending.mixin.mystcraft;

import java.awt.image.BufferedImage;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.xcompwiz.mystcraft.client.render.PageBuilder;

/** Keeps symbol images in a format that {@link PageSpriteMixin} can read directly. */
@Mixin(value = PageBuilder.class, remap = false)
public abstract class PageBuilderMixin {

    @ModifyExpressionValue(
        method = "buildSymbolImage",
        at = @At(
            value = "INVOKE",
            target = "Ljavax/imageio/ImageIO;read(Ljava/io/InputStream;)Ljava/awt/image/BufferedImage;"))
    private static BufferedImage pepesmending$convert(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage converted = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        converted.setRGB(0, 0, width, height, image.getRGB(0, 0, width, height, null, 0, width), 0, width);
        return converted;
    }

}
