package com.sumirelabs.pepesmending.mixin.valkyrienskies;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraftforge.common.capabilities.Capability;

/** Gives access to what Valkyrien Skies attaches to every entity. */
@Pseudo
@Mixin(targets = "org.valkyrienskies.mod.common.capability.VSCapabilityRegistry", remap = false)
public interface ShipCapabilitiesAccessor {

    /** The ship that the entity stands on. */
    @Accessor("VS_ENTITY_SHIP_DRAGGABLE")
    static Capability<?> pepesmending$draggable() {
        throw new AssertionError();
    }

    /** The place on a ship that the entity is fixed to. */
    @Accessor("VS_SHIP_ANCHORED_MOUNT")
    static Capability<?> pepesmending$anchoredMount() {
        throw new AssertionError();
    }

}
