package com.sumirelabs.pepesmending.mixin.minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Gives dedicated servers {@code setVelocity} and {@code rayTrace}.
 * <p>
 * Minecraft has a few harmless methods that only exist on the client. Mods that call them anywhere else work in
 * singleplayer, but crash, disconnect players or do nothing on a dedicated server. This and the other patches named
 * after a Minecraft class plus {@code Server} put such methods back. They need the names the game uses at runtime.
 */
@Mixin(Entity.class)
public abstract class EntityServerMixin {

    @Shadow public World world;
    @Shadow public double motionX;
    @Shadow public double motionY;
    @Shadow public double motionZ;

    @Shadow
    public abstract Vec3d getPositionEyes(float partialTicks);

    @Shadow
    public abstract Vec3d getLook(float partialTicks);

    /** {@code setVelocity}, used by Blood Magic's Flight Scroll and Ars Magica 2's Whirlwind. */
    @Unique(silent = true)
    public void func_70016_h(double x, double y, double z) {
        motionX = x;
        motionY = y;
        motionZ = z;
    }

    /** {@code rayTrace}, used by MFFS, Botania Applie and Compact Machines. */
    @Unique(silent = true)
    public RayTraceResult func_174822_a(double distance, float partialTicks) {
        Vec3d eyes = getPositionEyes(partialTicks);
        Vec3d look = getLook(partialTicks);
        Vec3d end = eyes.add(look.x * distance, look.y * distance, look.z * distance);
        return world.rayTraceBlocks(eyes, end, false, false, true);
    }

}
