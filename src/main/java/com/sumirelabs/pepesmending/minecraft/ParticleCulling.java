package com.sumirelabs.pepesmending.minecraft;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;

import com.sumirelabs.pepesmending.mixin.valkyrienskies.ShipParticleSpawnerInvoker;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.culling.ClippingHelperImpl;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Loader;

/** Finds out which particles are not on the screen. For the render thread only. */
public final class ParticleCulling {

    /** Particles of Minecraft that change their size while they are drawn are never larger than this. */
    private static final float SPARE_ROOM = 1;

    /** Draws itself, but with the usual size. */
    private static final String OCEANIC_EXPANSE = "com.sirsquidly.oe.client.particle.ParticleBase";

    private static final boolean SHIPS = Loader.isModLoaded("valkyrienskies");
    private static final ClippingHelperImpl VIEW = new ClippingHelperImpl();
    private static double viewX, viewY, viewZ;
    private static Map<Particle, ?> onShips = Collections.emptyMap();

    /** How much larger than usual a particle can be, or NaN if nothing is known about it. */
    private static final ClassValue<Float> EXTRA_SIZE = new ClassValue<>() {

        @Override
        protected Float computeValue(Class<?> type) {
            for (Class<?> c = type; c != Particle.class && c != null; c = c.getSuperclass()) {
                if (!drawsItself(c) || c.getName().equals(OCEANIC_EXPANSE)) continue;
                // The flash of a firework is much larger than its size says.
                boolean known = c.getName().startsWith("net.minecraft.client.particle.") && !c.getName().contains("Firework");
                return known ? SPARE_ROOM : Float.NaN;
            }
            return 0F;
        }
    };

    private ParticleCulling() {}

    /** Whether the class has its own version of {@code renderParticle}. Its name differs in a development setup. */
    private static boolean drawsItself(Class<?> type) {
        try {
            for (Method method : type.getDeclaredMethods()) {
                Class<?>[] args = method.getParameterTypes();
                if (args.length == 8 && args[0] == BufferBuilder.class && args[1] == Entity.class &&
                    method.getReturnType() == void.class) {
                    return true;
                }
            }
            return false;
        } catch (LinkageError e) {
            // Another method needs a mod that is not installed, so nobody can tell.
            return true;
        }
    }

    /**
     * Reads the view from OpenGL, where the camera and everything that shakes it already are. The position is the one
     * that the particles are drawn relative to.
     */
    public static void start(World world, double x, double y, double z) {
        VIEW.init();
        viewX = x;
        viewY = y;
        viewZ = z;
        // Valkyrien Skies draws particles of a ship somewhere else.
        onShips = SHIPS && world != null ? ShipParticleSpawnerInvoker.pepesmending$getShipParticles(world) :
            Collections.emptyMap();
    }

    /** @param scale the size of the particle, a tenth of it is half of its width */
    public static boolean isOutside(Particle particle, double x, double y, double z, float scale) {
        float extra = EXTRA_SIZE.get(particle.getClass());
        // Particles of other mods and particles in the hands of players or in front of the camera.
        if (extra != extra || extra != 0 && particle.getFXLayer() == 3) return false;
        // The distance from the middle to a corner.
        double radius = 0.1 * 1.42 * Math.abs(scale) + extra;
        double dx = x - viewX;
        double dy = y - viewY;
        double dz = z - viewZ;
        for (float[] plane : VIEW.frustum) {
            if (plane[0] * dx + plane[1] * dy + plane[2] * dz + plane[3] <= -radius) {
                return onShips.isEmpty() || !onShips.containsKey(particle);
            }
        }
        return false;
    }

}
