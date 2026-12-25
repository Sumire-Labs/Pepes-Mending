package com.sumirelabs.pepesmending.mekanism;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.WeakHashMap;

import mekanism.client.render.transmitter.RenderTransmitterBase;
import mekanism.common.ColourRGBA;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;

/** The contents of a pipe or cable towards one side with a certain texture, ready to be drawn in any color. */
public final class PipeContents {

    private static final int VERTEX_SIZE = DefaultVertexFormats.ITEM.getIntegerSize();
    private static final int COLOR_INDEX = DefaultVertexFormats.ITEM.getColorOffset() / Integer.BYTES;
    private static final int WHITE = 0xFFFFFFFF;

    /** Textures are replaced when the resources are reloaded. */
    private static final Map<TextureAtlasSprite, Map<IBakedModel, PipeContents>> KNOWN = new WeakHashMap<>();
    private static boolean recording;

    private final int[] vertices;
    /** The colors of the model itself, one for each corner. */
    private final int[] modelColors;
    private final float minU, maxU, minV, maxV;
    private int argb = WHITE;

    private PipeContents(int[] vertices, TextureAtlasSprite texture) {
        this.vertices = vertices;
        this.modelColors = new int[vertices.length / VERTEX_SIZE];
        for (int i = 0; i < modelColors.length; i++) modelColors[i] = vertices[i * VERTEX_SIZE + COLOR_INDEX];
        this.minU = texture.getMinU();
        this.maxU = texture.getMaxU();
        this.minV = texture.getMinV();
        this.maxV = texture.getMaxV();
    }

    /** @return false if Mekanism has to draw them itself */
    public static boolean draw(RenderTransmitterBase<?> renderer, BufferBuilder buffer, TextureAtlasSprite texture,
        IBakedModel model, int argb) {
        if (recording || !DefaultVertexFormats.ITEM.equals(buffer.getVertexFormat())) return false;
        Map<IBakedModel, PipeContents> models = KNOWN.computeIfAbsent(texture, key -> new IdentityHashMap<>());
        PipeContents contents = models.get(model);
        if (contents == null || contents.hasMoved(texture)) {
            contents = new PipeContents(record(renderer, texture, model), texture);
            models.put(model, contents);
        }
        contents.setColor(argb);
        buffer.addVertexData(contents.vertices);
        return true;
    }

    /** Lets Mekanism draw them in white once, which leaves the colors of the model as they are. */
    private static int[] record(RenderTransmitterBase<?> renderer, TextureAtlasSprite texture, IBakedModel model) {
        BufferBuilder buffer = new BufferBuilder(1024);
        recording = true;
        try {
            renderer.renderTransparency(buffer, texture, model, new ColourRGBA(1.0, 1.0, 1.0, 1.0));
        } finally {
            recording = false;
        }
        buffer.finishDrawing();
        int[] vertices = new int[buffer.getVertexCount() * VERTEX_SIZE];
        buffer.getByteBuffer().asIntBuffer().get(vertices);
        return vertices;
    }

    private boolean hasMoved(TextureAtlasSprite texture) {
        return minU != texture.getMinU() || maxU != texture.getMaxU()
            || minV != texture.getMinV()
            || maxV != texture.getMaxV();
    }

    private void setColor(int argb) {
        if (this.argb == argb) return;
        this.argb = argb;
        int modelColor = 0, color = 0;
        for (int i = 0; i < modelColors.length; i++) {
            if (i == 0 || modelColors[i] != modelColor) {
                modelColor = modelColors[i];
                color = multiply(modelColor, argb);
            }
            vertices[i * VERTEX_SIZE + COLOR_INDEX] = color;
        }
    }

    /** Multiplies them like Forge does. The colors of vertices have red and blue the other way around. */
    private static int multiply(int abgr, int argb) {
        return multiply(abgr, argb >> 16, 0) | multiply(abgr, argb >> 8, 8)
            | multiply(abgr, argb, 16)
            | multiply(abgr, argb >> 24, 24);
    }

    private static int multiply(int abgr, int value, int shift) {
        float color = (float) (value & 0xFF) / 0xFF;
        float modelColor = (float) (abgr >> shift & 0xFF) / 0xFF;
        return Math.round(color * modelColor * 0xFF) << shift;
    }

}
