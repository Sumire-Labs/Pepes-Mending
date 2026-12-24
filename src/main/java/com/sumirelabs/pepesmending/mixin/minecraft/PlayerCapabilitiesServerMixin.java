package com.sumirelabs.pepesmending.mixin.minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import net.minecraft.entity.player.PlayerCapabilities;

/**
 * Gives dedicated servers {@code setFlySpeed}, see {@link EntityServerMixin}. Ars Magica 2's Tailwind uses it.
 */
@Mixin(PlayerCapabilities.class)
public abstract class PlayerCapabilitiesServerMixin {

    @Shadow private float flySpeed;

    @Unique(silent = true)
    public void func_75092_a(float speed) {
        flySpeed = speed;
    }

}
