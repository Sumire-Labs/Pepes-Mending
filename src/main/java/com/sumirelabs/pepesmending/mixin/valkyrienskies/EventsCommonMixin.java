package com.sumirelabs.pepesmending.mixin.valkyrienskies;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.sumirelabs.pepesmending.valkyrienskies.RecentShip;
import com.sumirelabs.pepesmending.valkyrienskies.ShipPresence;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

/**
 * Makes ticks shorter in dimensions without ships.
 * <p>
 * Each tick looked for a ship below every single entity, even if the dimension has never had one. Entities that
 * touched a ship a moment ago are still looked at, because they may have to forget a ship in another dimension.
 */
@Pseudo
@Mixin(targets = "org.valkyrienskies.mod.common.EventsCommon", remap = false)
public abstract class EventsCommonMixin {

    @WrapOperation(
        method = "onWorldTickEvent",
        at = @At(
            value = "INVOKE",
            target = "Lorg/valkyrienskies/mod/common/ships/ship_world/IPhysObjectWorld;tick()V"))
    private static void pepesmending$checkForShips(@Coerce Object manager, Operation<Void> original,
                                                   @Share("hasShips") LocalBooleanRef hasShips) {
        original.call(manager);
        hasShips.set(!(manager instanceof ShipPresence) || ((ShipPresence) manager).pepesmending$hasShips());
    }

    @WrapWithCondition(
        method = "onWorldTickEvent",
        at = @At(
            value = "INVOKE",
            target = "Lorg/valkyrienskies/mod/common/ships/entity_interaction/EntityDraggable;tickAddedVelocityForWorld(Lnet/minecraft/world/World;)V"))
    private static boolean pepesmending$onlyRecentWithoutShips(World world, @Share("hasShips") LocalBooleanRef hasShips) {
        if (hasShips.get()) return true;
        for (Entity entity : world.loadedEntityList) {
            if (!entity.isDead
                && entity.getCapability(ShipCapabilitiesAccessor.pepesmending$draggable(), null) instanceof RecentShip ship
                && ship.pepesmending$isRecent()) {
                EntityDraggableInvoker.pepesmending$update(entity);
            }
        }
        return false;
    }

}
