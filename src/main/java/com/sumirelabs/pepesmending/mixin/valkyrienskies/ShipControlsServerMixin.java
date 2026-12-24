package com.sumirelabs.pepesmending.mixin.valkyrienskies;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import com.sumirelabs.pepesmending.valkyrienskies.ControlKeys;

/**
 * Makes the Ship Helm, Speed Telegraph and Lift Lever work on dedicated servers.
 * <p>
 * They look up their key bindings when they are created. Without a class for them, the server couldn't create the
 * controls, and the blocks couldn't be broken either. {@link ControlKeys} removes that part before this is applied.
 */
@Pseudo
@Mixin(
    targets = { "org.valkyrienskies.addon.control.tileentity.TileEntityShipHelm",
        "org.valkyrienskies.addon.control.tileentity.TileEntitySpeedTelegraph",
        "org.valkyrienskies.addon.control.tileentity.TileEntityLiftLever" },
    remap = false)
public abstract class ShipControlsServerMixin {}
