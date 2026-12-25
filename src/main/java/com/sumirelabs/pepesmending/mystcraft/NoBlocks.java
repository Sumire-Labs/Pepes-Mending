package com.sumirelabs.pepesmending.mystcraft;

/** The counts of a kind of block that was never found, one for each position in a chunk. Never write to it. */
public final class NoBlocks {

    public static final int[] COUNTS = new int[16 * 16 * 256];

    private NoBlocks() {}

}
