package com.sumirelabs.pepesmending.valkyrienskies;

/** What Valkyrien Skies looks up again and again about a dimension. Null means not looked up yet. */
public interface ShipWorldCache {

    Object pepesmending$getShipWorld();

    void pepesmending$setShipWorld(Object shipWorld);

    Boolean pepesmending$isRealWorld();

    void pepesmending$setRealWorld(Boolean realWorld);

}
