package com.sumirelabs.pepesmending.minecraft;

import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;

/**
 * Uploads the sprites of a texture atlas in large pieces instead of one by one.
 * <p>
 * Worker threads copy the pixels into each piece. Only the calling thread uses OpenGL.
 */
public final class AtlasUpload {

    /** 16 MiB, as much as Minecraft's own upload buffer. */
    private static final int BUFFER_PIXELS = 4 << 20;
    private static final int ROWS_PER_TASK = 16;

    private final int width;
    private final int height;
    private final int mipmapLevels;
    private final List<Sprite> sprites = new ArrayList<>();
    private boolean finished;

    public AtlasUpload(int width, int height, int mipmapLevels) {
        this.width = width;
        this.height = height;
        this.mipmapLevels = mipmapLevels;
    }

    /**
     * @param pixels one array per mipmap level. They must not change before {@link #finish}.
     * @return false if the caller has to upload this sprite itself, after calling {@link #finish}
     */
    public boolean add(int[][] pixels, int x, int y, int spriteWidth, int spriteHeight) {
        Sprite sprite = new Sprite(pixels, x, y, spriteWidth, spriteHeight);
        if (finished || !fits(sprite)) return false;
        sprites.add(sprite);
        return true;
    }

    private boolean fits(Sprite sprite) {
        if (sprite.x < 0 || sprite.y < 0 || sprite.x + sprite.width > width || sprite.y + sprite.height > height) {
            return false;
        }
        for (int level = 0; level <= mipmapLevels && sprite.hasLevel(level); level++) {
            int[] pixels = sprite.pixels[level];
            if (pixels == null || pixels.length < (sprite.width >> level) * (sprite.height >> level)) return false;
        }
        return true;
    }

    /**
     * Uploads the added sprites to the bound texture. The space between them becomes transparent, so nothing may be
     * uploaded before this, and no sprite can be added after it.
     */
    public void finish() {
        if (finished) return;
        finished = true;
        if (sprites.isEmpty()) return;

        IntBuffer buffer = null;
        for (int level = 0; level <= mipmapLevels; level++) {
            int levelWidth = width >> level;
            int levelHeight = height >> level;
            if (levelWidth == 0 || levelHeight == 0) break;

            int maxRows = Math.min(levelHeight, Math.max(1, BUFFER_PIXELS / levelWidth));
            if (buffer == null) buffer = GLAllocation.createDirectIntBuffer(levelWidth * maxRows);
            for (int top = 0; top < levelHeight; top += maxRows) {
                int rows = Math.min(maxRows, levelHeight - top);
                if (!compose(buffer, level, levelWidth, top, rows)) continue;
                buffer.position(0).limit(levelWidth * rows);
                GlStateManager.glTexSubImage2D(
                    GL11.GL_TEXTURE_2D,
                    level,
                    0,
                    top,
                    levelWidth,
                    rows,
                    GL12.GL_BGRA,
                    GL12.GL_UNSIGNED_INT_8_8_8_8_REV,
                    buffer);
            }
        }

        // Minecraft sets these for every sprite, so the last one decides.
        boolean mipmap = sprites.get(sprites.size() - 1).pixels.length > 1;
        GlStateManager.glTexParameteri(
            GL11.GL_TEXTURE_2D,
            GL11.GL_TEXTURE_MIN_FILTER,
            mipmap ? GL11.GL_NEAREST_MIPMAP_LINEAR : GL11.GL_NEAREST);
        GlStateManager.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GlStateManager.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
        GlStateManager.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT);
        sprites.clear();
    }

    /** @return false if there are no sprites in these rows */
    private boolean compose(IntBuffer buffer, int level, int levelWidth, int top, int rows) {
        List<Sprite> inPiece = new ArrayList<>();
        for (Sprite sprite : sprites) {
            if (sprite.hasLevel(level) && sprite.touches(level, top, top + rows)) inPiece.add(sprite);
        }
        if (inPiece.isEmpty()) return false;

        buffer.clear();
        int[] emptyRow = new int[levelWidth];
        // Split by rows, not by sprites: sprites that overlap then still end up in the order they were added.
        IntStream.range(0, (rows + ROWS_PER_TASK - 1) / ROWS_PER_TASK).parallel().forEach(task -> {
            int from = task * ROWS_PER_TASK;
            int to = Math.min(rows, from + ROWS_PER_TASK);
            IntBuffer target = buffer.duplicate();
            target.position(from * levelWidth);
            for (int row = from; row < to; row++) target.put(emptyRow);
            for (Sprite sprite : inPiece) {
                if (sprite.touches(level, top + from, top + to)) {
                    sprite.copyRows(target, level, levelWidth, top, from, to);
                }
            }
        });
        return true;
    }

    private record Sprite(int[][] pixels, int x, int y, int width, int height) {

        boolean hasLevel(int level) {
            return level < pixels.length && width >> level > 0 && height >> level > 0;
        }

        boolean touches(int level, int fromRow, int toRow) {
            int top = y >> level;
            return top < toRow && top + (height >> level) > fromRow;
        }

        void copyRows(IntBuffer target, int level, int levelWidth, int pieceTop, int fromRow, int toRow) {
            int spriteWidth = width >> level;
            int top = (y >> level) - pieceTop;
            int last = Math.min(toRow, top + (height >> level));
            for (int row = Math.max(fromRow, top); row < last; row++) {
                target.position(row * levelWidth + (x >> level));
                target.put(pixels[level], (row - top) * spriteWidth, spriteWidth);
            }
        }

    }

}
