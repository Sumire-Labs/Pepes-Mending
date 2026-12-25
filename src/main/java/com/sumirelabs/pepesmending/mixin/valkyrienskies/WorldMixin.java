package com.sumirelabs.pepesmending.mixin.valkyrienskies;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.sumirelabs.pepesmending.valkyrienskies.ShipWorldCache;

import net.minecraft.world.World;

/** Keeps the answers of {@link ValkyrienUtilsMixin}. */
@Mixin(World.class)
public abstract class WorldMixin implements ShipWorldCache {

    @Unique private Object pepesmending$shipWorld;
    @Unique private Boolean pepesmending$realWorld;

    @Override
    public Object pepesmending$getShipWorld() {
        return pepesmending$shipWorld;
    }

    @Override
    public void pepesmending$setShipWorld(Object shipWorld) {
        pepesmending$shipWorld = shipWorld;
    }

    @Override
    public Boolean pepesmending$isRealWorld() {
        return pepesmending$realWorld;
    }

    @Override
    public void pepesmending$setRealWorld(Boolean realWorld) {
        pepesmending$realWorld = realWorld;
    }

}
