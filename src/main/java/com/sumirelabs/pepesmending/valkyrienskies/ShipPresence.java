package com.sumirelabs.pepesmending.valkyrienskies;

/** The ship manager of a dimension on the server. */
public interface ShipPresence {

    /** Entities that just lost their ship need a moment to come to rest. */
    int GRACE_TICKS = 200;

    /** Whether the dimension has ships, or had some a few seconds ago. */
    boolean pepesmending$hasShips();

}
