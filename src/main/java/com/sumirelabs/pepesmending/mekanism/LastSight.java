package com.sumirelabs.pepesmending.mekanism;

/** A pipe, cable or evaporation tower that remembers for a moment whether the player can see into it. */
public interface LastSight {

    /** The result of the last check, or null if that was too long ago. */
    Boolean pepesmending$getLastSight();

    void pepesmending$setLastSight(boolean inSight);

}
