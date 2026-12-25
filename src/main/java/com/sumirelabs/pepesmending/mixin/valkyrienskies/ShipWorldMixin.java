package com.sumirelabs.pepesmending.mixin.valkyrienskies;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.sumirelabs.pepesmending.valkyrienskies.LoadedShips;

/** Asks the ship manager of the dimension, see {@link ShipManagersMixin}. */
@Pseudo
@Mixin(targets = "org.valkyrienskies.mod.common.capability.ship_world.ImplCapabilityShipWorld", remap = false)
public abstract class ShipWorldMixin implements LoadedShips {

    @Unique private Object pepesmending$manager;

    @Inject(method = "setManager", at = @At("HEAD"))
    private void pepesmending$keepManager(@Coerce Object manager, CallbackInfo ci) {
        pepesmending$manager = manager;
    }

    @Override
    public boolean pepesmending$isEmpty() {
        return pepesmending$manager instanceof LoadedShips ships && ships.pepesmending$isEmpty();
    }

}
