package com.sumirelabs.pepesmending.codechickenlib;

/** Implemented by the data that CodeChickenLib keeps for the chunks of a world. */
public interface UnloadedChunks {

    /** Drops the data of chunks that were unloaded without being saved. */
    void pepesmending$forgetUnloaded();

}
