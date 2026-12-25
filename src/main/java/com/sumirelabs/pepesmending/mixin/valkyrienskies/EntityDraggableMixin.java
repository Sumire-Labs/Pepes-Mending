package com.sumirelabs.pepesmending.mixin.valkyrienskies;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.sumirelabs.pepesmending.valkyrienskies.LoadedShips;

import net.minecraft.entity.Entity;

/**
 * Makes entities on the ground faster while no ship is loaded.
 * <p>
 * Before each of their steps, Valkyrien Skies searched the entities around for a boat below them that is on a ship.
 */
@Pseudo
@Mixin(targets = "org.valkyrienskies.mod.common.ships.entity_interaction.EntityDraggable", remap = false)
public abstract class EntityDraggableMixin {

    @Inject(method = "getShipFromBoatBelow", at = @At("HEAD"), cancellable = true)
    private static void pepesmending$onlyWithShips(Entity entity, CallbackInfoReturnable<Object> cir) {
        if (LoadedShips.isEmpty(entity.world)) cir.setReturnValue(null);
    }

}
