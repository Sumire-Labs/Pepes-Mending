package com.sumirelabs.pepesmending.mixin.mystcraft;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.xcompwiz.mystcraft.api.word.DrawableWord;
import com.xcompwiz.mystcraft.client.render.PageBuilder;

/**
 * Draws the symbols on Mystcraft's pages faster.
 * <p>
 * Mystcraft draws a page for every symbol while textures load, and reads and writes each pixel through Java's color
 * conversion. That is over 60 million pixels with a few hundred symbols. This does the same on plain numbers.
 */
@Mixin(value = PageBuilder.PageSprite.class, remap = false)
public abstract class PageSpriteMixin {

    @Unique private static final int pepesmending$SIZE = 64;
    @Unique private static final int pepesmending$COLUMNS = 8;

    @Shadow
    private static int blend(int targetInitialColor, int currentColor, int targetColor) {
        throw new AssertionError();
    }

    @Inject(method = "stitchWord", at = @At("HEAD"), cancellable = true)
    private static void pepesmending$drawFast(BufferedImage page, DrawableWord word, Rectangle area,
        BufferedImage source, CallbackInfo ci) {
        BufferedImage symbols = word == null ? source : PageBuilder.buildSymbolImage(word.imageSource());
        List<Integer> components = word == null ? Collections.emptyList() : word.components();
        List<Integer> colors = word == null ? Collections.emptyList() : word.colors();
        if (components.isEmpty()) {
            components = Collections.singletonList(0);
            colors = Collections.emptyList();
        }
        if (!pepesmending$canDrawFast(page, area, symbols, components)) return;

        int size = pepesmending$SIZE;
        int[] pagePixels = (int[]) page.getRaster().getDataElements(area.x, area.y, size, size, null);
        int[] symbolPixels = new int[size * size];
        for (int i = 0; i < components.size(); i++) {
            int color = colors.isEmpty() ? 0 : colors.get(i < colors.size() ? i : 0);
            int component = components.get(i);
            symbols.getRaster().getDataElements(
                component % pepesmending$COLUMNS * size,
                component / pepesmending$COLUMNS * size,
                size,
                size,
                symbolPixels);
            for (int pixel = 0; pixel < symbolPixels.length; pixel++) {
                int symbolPixel = symbolPixels[pixel];
                if (symbolPixel >>> 24 != 0) pagePixels[pixel] = blend(color, symbolPixel, pagePixels[pixel]);
            }
        }
        page.getRaster().setDataElements(area.x, area.y, size, size, pagePixels);
        ci.cancel();
    }

    @Unique
    private static boolean pepesmending$canDrawFast(BufferedImage page, Rectangle area, BufferedImage symbols,
        List<Integer> components) {
        int size = pepesmending$SIZE;
        if (page.getType() != BufferedImage.TYPE_INT_ARGB || symbols.getType() != BufferedImage.TYPE_INT_ARGB
            || symbols.getWidth() < pepesmending$COLUMNS * size
            || area.x < 0
            || area.y < 0
            || area.x + size > page.getWidth()
            || area.y + size > page.getHeight()) {
            return false;
        }
        int count = symbols.getHeight() / size * pepesmending$COLUMNS;
        for (int component : components) {
            if (component < 0 || component >= count) return false;
        }
        return true;
    }

}
