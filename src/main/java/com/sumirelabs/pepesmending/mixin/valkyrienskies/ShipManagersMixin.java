package com.sumirelabs.pepesmending.mixin.valkyrienskies;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

import com.sumirelabs.pepesmending.valkyrienskies.LoadedShips;

/** Tells whether any ship is loaded. This is the list that Valkyrien Skies itself searches for ships at a place. */
@Pseudo
@Mixin(
    targets = { "org.valkyrienskies.mod.common.ships.ship_world.WorldClientShipManager",
        "org.valkyrienskies.mod.common.ships.ship_world.WorldServerShipManager" },
    remap = false)
public abstract class ShipManagersMixin implements LoadedShips {

    @Shadow(remap = false)
    public abstract Iterable<?> getAllLoadedPhysObj();

    @Override
    public boolean pepesmending$isEmpty() {
        return !getAllLoadedPhysObj().iterator().hasNext();
    }

}
