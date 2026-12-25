package com.sumirelabs.pepesmending.mixin.valkyrienskies;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.sumirelabs.pepesmending.valkyrienskies.ShipPresence;

/** Remembers whether a dimension has ships, see {@link EventsCommonMixin}. */
@Pseudo
@Mixin(targets = "org.valkyrienskies.mod.common.ships.ship_world.WorldServerShipManager", remap = false)
public abstract class WorldServerShipManagerMixin implements ShipPresence {

    @Unique private int pepesmending$ticksWithoutShips;

    @Inject(method = "tick", at = @At("HEAD"))
    private void pepesmending$count(CallbackInfo ci) {
        if (pepesmending$ticksWithoutShips <= GRACE_TICKS) pepesmending$ticksWithoutShips++;
    }

    /** Runs for every ship of the dimension, whether it is loaded or not. */
    @Inject(
        method = "tick",
        at = @At(
            value = "FIELD",
            target = "Lorg/valkyrienskies/mod/common/ships/ShipData;entityCarrierDead:Z",
            ordinal = 0))
    private void pepesmending$foundShip(CallbackInfo ci) {
        pepesmending$ticksWithoutShips = 0;
    }

    @Override
    public boolean pepesmending$hasShips() {
        return pepesmending$ticksWithoutShips <= GRACE_TICKS;
    }

}
