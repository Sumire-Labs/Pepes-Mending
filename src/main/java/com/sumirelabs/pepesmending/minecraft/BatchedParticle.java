package com.sumirelabs.pepesmending.minecraft;

import net.minecraft.util.ResourceLocation;

/** A particle with an image of its own that can be drawn together with others through {@link ParticleBatch}. */
public interface BatchedParticle {

    ResourceLocation pepesmending$getTexture();

}
