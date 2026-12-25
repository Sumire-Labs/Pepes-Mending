package com.sumirelabs.pepesmending.mixin.valkyrienskies;

import java.util.UUID;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.sumirelabs.pepesmending.valkyrienskies.RecentShip;
import com.sumirelabs.pepesmending.valkyrienskies.ShipPresence;

/** Remembers whether an entity touched a ship a moment ago, see {@link EventsCommonMixin}. */
@Pseudo
@Mixin(
    targets = "org.valkyrienskies.mod.common.capability.entity_ship_draggable.ImplCapabilityEntityShipDraggable",
    remap = false)
public abstract class EntityShipDraggableMixin implements RecentShip {

    @Unique private int pepesmending$ticksLeft;

    @Inject(method = "setLastTouchedShip", at = @At("HEAD"))
    private void pepesmending$touched(@Coerce Object ship, CallbackInfo ci) {
        if (ship != null) pepesmending$ticksLeft = ShipPresence.GRACE_TICKS;
    }

    /** Also runs when an entity is loaded that was on a ship when it was saved. */
    @Inject(method = "setPendingShipPosition", at = @At("HEAD"))
    private void pepesmending$waits(UUID ship, @Coerce Object position, boolean teleport, CallbackInfo ci) {
        if (ship != null) pepesmending$ticksLeft = ShipPresence.GRACE_TICKS;
    }

    @Override
    public boolean pepesmending$isRecent() {
        if (pepesmending$ticksLeft == 0) return false;
        pepesmending$ticksLeft--;
        return true;
    }

}
