package com.sumirelabs.pepesmending.mixin.minecraft;

import java.util.ArrayDeque;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.sumirelabs.pepesmending.minecraft.CullableParticle;
import com.sumirelabs.pepesmending.minecraft.ParticleBatch;
import com.sumirelabs.pepesmending.minecraft.ParticleCulling;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

/**
 * Makes places with many particles faster, for example everything near water.
 * <p>
 * Minecraft also draws the particles behind the player. StellarCore wants to leave them out, but its patch gives way to
 * one of Valkyrien Skies. The conditions come before the patches of other mods and save their work for each of these
 * particles as well.
 */
@Mixin(value = ParticleManager.class, priority = 3000)
public abstract class ParticleManagerMixin {

    @Shadow protected World world;
    @Shadow @Final public ArrayDeque<Particle>[][] fxLayers;

    @Inject(method = "renderParticles", at = @At("HEAD"))
    private void pepesmending$readView(Entity viewer, float partialTicks, CallbackInfo ci) {
        ParticleCulling.start(world, viewer.lastTickPosX + (viewer.posX - viewer.lastTickPosX) * partialTicks,
            viewer.lastTickPosY + (viewer.posY - viewer.lastTickPosY) * partialTicks,
            viewer.lastTickPosZ + (viewer.posZ - viewer.lastTickPosZ) * partialTicks);
    }

    @WrapWithCondition(
        method = "renderParticles",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/particle/Particle;renderParticle(Lnet/minecraft/client/renderer/BufferBuilder;Lnet/minecraft/entity/Entity;FFFFFF)V"))
    private boolean pepesmending$onlyOnScreen(Particle particle, BufferBuilder buffer, Entity viewer,
                                              float partialTicks, float rotationX, float rotationZ, float rotationYZ,
                                              float rotationXY, float rotationXZ) {
        return !((CullableParticle) particle).pepesmending$isOutside(partialTicks);
    }

    /** These particles draw themselves, and those of Oceanic Expanse are drawn together. */
    @WrapMethod(method = "renderLitParticles")
    private void pepesmending$batchLit(Entity viewer, float partialTicks, Operation<Void> original) {
        if (fxLayers[3][0].isEmpty() && fxLayers[3][1].isEmpty()) {
            original.call(viewer, partialTicks);
            return;
        }
        // Oceanic Expanse uses the other old position of the viewer. They differ when the viewer is teleported.
        ParticleCulling.start(world, viewer.prevPosX + (viewer.posX - viewer.prevPosX) * partialTicks,
            viewer.prevPosY + (viewer.posY - viewer.prevPosY) * partialTicks,
            viewer.prevPosZ + (viewer.posZ - viewer.prevPosZ) * partialTicks);
        ParticleBatch.start();
        try {
            original.call(viewer, partialTicks);
        } finally {
            ParticleBatch.stop();
        }
    }

    @WrapWithCondition(
        method = "renderLitParticles",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/particle/Particle;renderParticle(Lnet/minecraft/client/renderer/BufferBuilder;Lnet/minecraft/entity/Entity;FFFFFF)V"))
    private boolean pepesmending$prepareLit(Particle particle, BufferBuilder buffer, Entity viewer, float partialTicks,
                                            float rotationX, float rotationZ, float rotationYZ, float rotationXY,
                                            float rotationXZ) {
        if (((CullableParticle) particle).pepesmending$isOutside(partialTicks)) return false;
        ParticleBatch.prepare(particle);
        return true;
    }

}
