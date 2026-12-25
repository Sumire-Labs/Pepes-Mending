package com.sumirelabs.pepesmending.minecraft;

import java.lang.ref.SoftReference;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

import com.sumirelabs.pepesmending.mixin.loliasm.TextureAtlasSpriteAccessor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

/** The frames of a sprite, compressed. A frame that is in use stays unpacked until memory runs short. */
public final class PackedFrames extends AbstractList<int[][]> {

    /** Contains {@link Frame}s, and the pixels themselves where a mod has replaced a frame. */
    private final List<Object> frames = new ArrayList<>();

    public PackedFrames(List<int[][]> frames) {
        for (int[][] frame : frames) this.frames.add(frame == null ? null : new Frame(frame));
    }

    /** Compresses animated sprites and those with a class of their own in the background. LoliASM drops the others. */
    public static void pack(Collection<TextureAtlasSprite> sprites) {
        List<TextureAtlasSprite> kept = new ArrayList<>();
        List<List<int[][]>> frames = new ArrayList<>();
        for (TextureAtlasSprite sprite : sprites) {
            if (sprite.getClass() == TextureAtlasSprite.class && !sprite.hasAnimationMetadata()) continue;
            List<int[][]> list = ((TextureAtlasSpriteAccessor) sprite).pepesmending$getFrames();
            if (list == null || list.getClass() != ArrayList.class || list.isEmpty()) continue;
            kept.add(sprite);
            frames.add(new ArrayList<>(list));
        }
        CompletableFuture.runAsync(() -> {
            List<PackedFrames> packed = new ArrayList<>();
            for (List<int[][]> list : frames) packed.add(new PackedFrames(list));
            Minecraft.getMinecraft().addScheduledTask(() -> {
                for (int i = 0; i < packed.size(); i++) {
                    TextureAtlasSpriteAccessor sprite = (TextureAtlasSpriteAccessor) kept.get(i);
                    // Its mod may have changed it in the meantime.
                    if (frames.get(i).equals(sprite.pepesmending$getFrames())) {
                        sprite.pepesmending$setFrames(packed.get(i));
                    }
                }
            });
        });
    }

    @Override
    public int[][] get(int index) {
        Object frame = frames.get(index);
        return frame instanceof Frame packed ? packed.unpack() : (int[][]) frame;
    }

    @Override
    public int size() {
        return frames.size();
    }

    @Override
    public int[][] set(int index, int[][] frame) {
        int[][] old = get(index);
        frames.set(index, frame);
        return old;
    }

    @Override
    public void add(int index, int[][] frame) {
        frames.add(index, frame);
        modCount++;
    }

    @Override
    public int[][] remove(int index) {
        int[][] old = get(index);
        frames.remove(index);
        modCount++;
        return old;
    }

    @Override
    public void clear() {
        frames.clear();
        modCount++;
    }

    private static final class Frame {

        private final byte[] packed;
        private final int length;
        private volatile SoftReference<int[][]> unpacked;

        /** @param levels the pixels of each mipmap level */
        Frame(int[][] levels) {
            int length = 1 + levels.length;
            for (int[] level : levels) if (level != null) length += level.length;
            this.length = length;

            ByteBuffer bytes = ByteBuffer.allocate(length * Integer.BYTES);
            IntBuffer ints = bytes.asIntBuffer();
            ints.put(levels.length);
            for (int[] level : levels) ints.put(level == null ? -1 : level.length);
            for (int[] level : levels) if (level != null) ints.put(level);

            Deflater deflater = new Deflater(Deflater.BEST_SPEED, true);
            try {
                deflater.setInput(bytes.array());
                deflater.finish();
                byte[] buffer = new byte[bytes.capacity()];
                int size = 0;
                while (!deflater.finished()) {
                    if (size == buffer.length) buffer = Arrays.copyOf(buffer, size * 2);
                    size += deflater.deflate(buffer, size, buffer.length - size);
                }
                packed = Arrays.copyOf(buffer, size);
            } finally {
                deflater.end();
            }
        }

        int[][] unpack() {
            SoftReference<int[][]> known = unpacked;
            int[][] levels = known == null ? null : known.get();
            if (levels != null) return levels;

            ByteBuffer bytes = ByteBuffer.allocate(length * Integer.BYTES);
            Inflater inflater = new Inflater(true);
            try {
                inflater.setInput(packed);
                inflater.inflate(bytes.array());
            } catch (DataFormatException e) {
                throw new IllegalStateException(e);
            } finally {
                inflater.end();
            }

            IntBuffer ints = bytes.asIntBuffer();
            levels = new int[ints.get()][];
            for (int i = 0; i < levels.length; i++) {
                int size = ints.get();
                if (size >= 0) levels[i] = new int[size];
            }
            for (int[] level : levels) if (level != null) ints.get(level);
            unpacked = new SoftReference<>(levels);
            return levels;
        }

    }

}
