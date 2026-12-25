package com.sumirelabs.pepesmending.valkyrienskies;

/** What Valkyrien Skies remembers about the ship of an entity. */
public interface RecentShip {

    /** Counts the ticks since the entity last touched a ship. True until it had some time to come to rest. */
    boolean pepesmending$isRecent();

}
