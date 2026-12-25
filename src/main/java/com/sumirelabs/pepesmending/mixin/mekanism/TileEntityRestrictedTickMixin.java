package com.sumirelabs.pepesmending.mixin.mekanism;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.sumirelabs.pepesmending.mekanism.ExtraTick;
import com.sumirelabs.pepesmending.mekanism.ExtraTickable;

import mekanism.common.tile.base.TileEntityRestrictedTick;

/**
 * Lets the Time in a Bottle speed up machines.
 * <p>
 * Mekanism ignores every tick of a block but the first in a game tick, and that is all the bottle does. The limit stays
 * for everything else.
 */
@Mixin(value = TileEntityRestrictedTick.class, remap = false)
public abstract class TileEntityRestrictedTickMixin implements ExtraTickable {

    @Shadow
    protected int ticksExisted;

    @Shadow
    public abstract void doRestrictedTick();

    @Override
    public void pepesmending$extraTick() {
        ExtraTick.run(this::doRestrictedTick);
        ticksExisted++;
    }

}
