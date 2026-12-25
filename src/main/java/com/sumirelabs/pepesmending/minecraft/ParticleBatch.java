package com.sumirelabs.pepesmending.minecraft;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;

/**
 * Draws successive particles with the same image together. They keep their order, so the picture stays the same. For the
 * render thread only.
 */
public final class ParticleBatch {

    private static boolean active;
    /** The image of the particles that wait in the buffer, or null if there are none. */
    private static ResourceLocation waiting;

    private ParticleBatch() {}

    /** From now on, a {@link BatchedParticle} only adds its corners to the buffer. */
    public static void start() {
        active = true;
        waiting = null;
    }

    public static boolean isActive() {
        return active;
    }

    /** Has to come before every particle. Draws the ones that wait if this one can't join them. */
    public static void prepare(Particle next) {
        if (waiting == null) return;
        if (!(next instanceof BatchedParticle batched) || !waiting.equals(batched.pepesmending$getTexture())) draw();
    }

    /** @return whether the particle is the first with its image and has to open the buffer */
    public static boolean join(ResourceLocation texture) {
        boolean first = waiting == null;
        waiting = texture;
        return first;
    }

    public static void stop() {
        active = false;
        if (waiting != null) draw();
    }

    /** The particles have already bound their image and turned on blending. */
    private static void draw() {
        waiting = null;
        Tessellator.getInstance().draw();
        GlStateManager.disableBlend();
    }

}
