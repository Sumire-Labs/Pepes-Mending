package com.sumirelabs.pepesmending.mixin.riftlib;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import com.sumirelabs.pepesmending.riftlib.LocatorParticles;

import anightdazingzoroark.riftlib.model.AnimatedLocator;
import anightdazingzoroark.riftlib.particle.ParticleInformation;
import anightdazingzoroark.riftlib.particle.RiftLibParticleEmitter;

/**
 * Fixes the crash of a dedicated server when somebody places a rope connector of SquirrelTweaks.
 * <p>
 * This method uses the client's world. Java checks a class as a whole when it is first used, so the server failed to
 * load it although it never creates particles.
 */
@Mixin(value = AnimatedLocator.class, remap = false)
public abstract class AnimatedLocatorMixin {

    /**
     * @author Sumire Labs
     * @reason Any other patch leaves the original code in the class.
     */
    @Overwrite
    public RiftLibParticleEmitter createParticleEmitter(ParticleInformation builder) {
        return LocatorParticles.create(builder, (AnimatedLocator) (Object) this);
    }

}
