package com.sumirelabs.pepesmending.minecraft;

/** Every particle. */
public interface CullableParticle {

    /** Whether it cannot be seen on the screen. */
    boolean pepesmending$isOutside(float partialTicks);

}
