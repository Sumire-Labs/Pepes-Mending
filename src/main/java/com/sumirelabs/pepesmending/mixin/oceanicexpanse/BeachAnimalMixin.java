package com.sumirelabs.pepesmending.mixin.oceanicexpanse;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.sirsquidly.oe.entity.EntityCrab;
import com.sirsquidly.oe.entity.EntityTurtle;

import net.minecraft.entity.Entity;

/**
 * Stops turtles and crabs from filling the beaches until the server lags.
 * <p>
 * They never despawn, and Minecraft's limit for water creatures doesn't count them. Lobsters check how many of them are
 * already around before they spawn, turtles and crabs didn't.
 */
@Mixin({ EntityTurtle.class, EntityCrab.class })
public abstract class BeachAnimalMixin {

    /** Same values as for lobsters. */
    @Unique private static final int PEPESMENDING$MAX_AROUND = 3;
    @Unique private static final double PEPESMENDING$RANGE = 64;

    @ModifyReturnValue(method = "getCanSpawnHere", at = @At("RETURN"))
    private boolean pepesmending$limit(boolean canSpawn) {
        if (!canSpawn) return false;
        Entity self = (Entity) (Object) this;
        return self.world.getEntitiesWithinAABB(self.getClass(), self.getEntityBoundingBox().grow(PEPESMENDING$RANGE))
            .size() <= PEPESMENDING$MAX_AROUND;
    }

}
