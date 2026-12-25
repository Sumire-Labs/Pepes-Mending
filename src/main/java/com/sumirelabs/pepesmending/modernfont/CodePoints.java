package com.sumirelabs.pepesmending.modernfont;

import java.util.Arrays;

/** Splits text into characters. */
public final class CodePoints {

    private CodePoints() {}

    /** Same as {@code text.codePoints().toArray()}, but without a stream. */
    public static int[] of(String text) {
        int[] points = new int[text.length()];
        int count = 0;
        for (int i = 0; i < text.length(); i += Character.charCount(points[count++])) {
            points[count] = text.codePointAt(i);
        }
        return count == points.length ? points : Arrays.copyOf(points, count);
    }

}
