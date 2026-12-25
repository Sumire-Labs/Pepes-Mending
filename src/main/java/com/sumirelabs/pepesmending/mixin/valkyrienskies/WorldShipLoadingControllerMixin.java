package com.sumirelabs.pepesmending.mixin.valkyrienskies;

import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps Valkyrien Skies from sending every player an empty list of ships in each tick. */
@Pseudo
@Mixin(targets = "org.valkyrienskies.mod.common.ships.ship_world.WorldShipLoadingController", remap = false)
public abstract class WorldShipLoadingControllerMixin {

    @Inject(method = "sendUpdatesPackets", at = @At("HEAD"), cancellable = true)
    private void pepesmending$onlyWithShips(Map<?, ?> before, Map<?, ?> now, CallbackInfo ci) {
        if (before.isEmpty() && now.isEmpty()) ci.cancel();
    }

}
