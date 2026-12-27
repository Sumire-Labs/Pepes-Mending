package com.sumirelabs.pepesmending.modularui;

import it.unimi.dsi.fastutil.ints.IntList;

/** Tells where the lines of a text end after long ones were wrapped. */
public interface LineEnds {

    /** For each line of the text, how many lines are drawn up to its end. The last one may be missing. */
    IntList pepesmending$getLineEnds();

}
