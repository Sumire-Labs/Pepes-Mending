package com.sumirelabs.pepesmending.riftlib;

import anightdazingzoroark.riftlib.model.AnimatedLocator;
import anightdazingzoroark.riftlib.particle.ParticleInformation;
import anightdazingzoroark.riftlib.particle.ParticleTicker;
import anightdazingzoroark.riftlib.particle.RiftLibParticleEmitter;
import net.minecraft.client.Minecraft;

/** Creates the particles of an animated model. Only for the client. */
public final class LocatorParticles {

    private LocatorParticles() {}

    public static RiftLibParticleEmitter create(ParticleInformation particle, AnimatedLocator locator) {
        RiftLibParticleEmitter emitter = new RiftLibParticleEmitter(particle, Minecraft.getMinecraft().world, locator);
        ParticleTicker.EMITTER_LIST.add(emitter);
        return emitter;
    }

}
