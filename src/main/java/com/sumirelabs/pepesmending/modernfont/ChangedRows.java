package com.sumirelabs.pepesmending.modernfont;

/** The rows of the font's texture with new letters that are not on the graphics card yet. There is only one texture. */
public final class ChangedRows {

    private static int first = Integer.MAX_VALUE;
    private static int end;

    private ChangedRows() {}

    public static void add(int first, int end) {
        ChangedRows.first = Math.min(ChangedRows.first, first);
        ChangedRows.end = Math.max(ChangedRows.end, end);
    }

    public static void clear() {
        first = Integer.MAX_VALUE;
        end = 0;
    }

    public static int first() {
        return first;
    }

    public static int count() {
        return end - first;
    }

}
