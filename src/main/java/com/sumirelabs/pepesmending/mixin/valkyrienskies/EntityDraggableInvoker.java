package com.sumirelabs.pepesmending.mixin.valkyrienskies;

import net.minecraft.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Gives access to what Valkyrien Skies does with a single entity each tick. */
@Pseudo
@Mixin(targets = "org.valkyrienskies.mod.common.ships.entity_interaction.EntityDraggable", remap = false)
public interface EntityDraggableInvoker {

    @Invoker("addEntityVelocityFromShipBelow")
    static void pepesmending$update(Entity entity) {
        throw new AssertionError();
    }

}
