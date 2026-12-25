package com.sumirelabs.pepesmending.mixin.valkyrienskies;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.sumirelabs.pepesmending.valkyrienskies.LoadedShips;

import net.minecraft.entity.Entity;
import net.minecraft.entity.MoverType;

/**
 * Makes the movement of entities faster while no ship is loaded.
 * <p>
 * Before each step of an entity, Valkyrien Skies made about 20 objects for collisions with ships.
 */
@Pseudo
@Mixin(targets = "org.valkyrienskies.mod.common.ships.entity_interaction.EntityCollisionInjector", remap = false)
public abstract class EntityCollisionInjectorMixin {

    @Inject(method = "alterEntityMovement", at = @At("HEAD"), cancellable = true)
    private static void pepesmending$onlyWithShips(Entity entity, MoverType type, double x, double y, double z,
                                                   CallbackInfoReturnable<Object> cir) {
        if (!LoadedShips.isEmpty(entity.world)) return;
        // The only thing that happened without ships. It can move the entity by a rounding error.
        entity.resetPositionToBB();
        cir.setReturnValue(null);
    }

}
