package com.sumirelabs.pepesmending.valkyrienskies;

import net.minecraft.world.World;

/** The ships of a dimension that are loaded at the moment. Valkyrien Skies finds nothing anywhere without them. */
public interface LoadedShips {

    boolean pepesmending$isEmpty();

    static boolean isEmpty(World world) {
        return ((ShipWorldCache) world).pepesmending$getShipWorld() instanceof LoadedShips ships
            && ships.pepesmending$isEmpty();
    }

}
