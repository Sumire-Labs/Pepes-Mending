package com.sumirelabs.pepesmending.mixin.minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import com.sumirelabs.pepesmending.minecraft.CullableParticle;
import com.sumirelabs.pepesmending.minecraft.ParticleCulling;

import net.minecraft.client.particle.Particle;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/**
 * Makes places with many particles faster, for example everything near water.
 * <p>
 * Every particle looked up its brightness in the world in every frame. That was half of the time needed for particles.
 * Now it looks again after each tick and when it has moved to another block.
 */
@Mixin(Particle.class)
public abstract class ParticleMixin implements CullableParticle {

    @Shadow protected World world;
    @Shadow protected double posX;
    @Shadow protected double posY;
    @Shadow protected double posZ;
    @Shadow protected double prevPosX;
    @Shadow protected double prevPosY;
    @Shadow protected double prevPosZ;
    @Shadow protected float particleScale;

    @Unique private int pepesmending$light;
    @Unique private int pepesmending$x;
    @Unique private int pepesmending$y;
    @Unique private int pepesmending$z;
    @Unique private long pepesmending$tick = Long.MIN_VALUE;

    @WrapMethod(method = "getBrightnessForRender")
    private int pepesmending$rememberLight(float partialTicks, Operation<Integer> original) {
        long now = world.getTotalWorldTime();
        int x = MathHelper.floor(posX);
        int y = MathHelper.floor(posY);
        int z = MathHelper.floor(posZ);
        if (now == pepesmending$tick && x == pepesmending$x && y == pepesmending$y && z == pepesmending$z) {
            return pepesmending$light;
        }
        pepesmending$light = original.call(partialTicks);
        pepesmending$x = x;
        pepesmending$y = y;
        pepesmending$z = z;
        pepesmending$tick = now;
        return pepesmending$light;
    }

    @Override
    public boolean pepesmending$isOutside(float partialTicks) {
        double x = prevPosX + (posX - prevPosX) * partialTicks;
        double y = prevPosY + (posY - prevPosY) * partialTicks;
        double z = prevPosZ + (posZ - prevPosZ) * partialTicks;
        return ParticleCulling.isOutside((Particle) (Object) this, x, y, z, particleScale);
    }

}
