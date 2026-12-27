package com.sumirelabs.pepesmending.ae2;

/** A slot of AE2, which can pretend once to hold a single item so that Minecraft doesn't draw the count. */
public interface SingleItemSlot {

    /** Makes the slot pretend again if AE2 asked for it and something else has looked into the slot since then. */
    void pepesmending$pretendAgain();

}
