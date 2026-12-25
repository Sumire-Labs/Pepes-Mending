package com.sumirelabs.pepesmending.mixin.oceanicexpanse;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.sirsquidly.oe.client.particle.ParticleBase;
import com.sumirelabs.pepesmending.minecraft.BatchedParticle;
import com.sumirelabs.pepesmending.minecraft.ParticleBatch;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.util.ResourceLocation;

/**
 * Makes places with many glowing particles faster, for example around glow squids.
 * <p>
 * Every particle was sent to the graphics card on its own. Now it only adds its corners to a buffer, which is drawn
 * when another image is needed. {@code ParticleManagerMixin} takes care of that.
 */
@Mixin(ParticleBase.class)
public abstract class ParticleBaseMixin implements BatchedParticle {

    @Shadow(remap = false) public ResourceLocation texture;

    @Override
    public ResourceLocation pepesmending$getTexture() {
        return texture;
    }

    @WrapWithCondition(
        method = "renderParticle",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/BufferBuilder;begin(ILnet/minecraft/client/renderer/vertex/VertexFormat;)V"))
    private boolean pepesmending$beginOnce(BufferBuilder buffer, int mode, VertexFormat format) {
        return !ParticleBatch.isActive() || ParticleBatch.join(texture);
    }

    @WrapWithCondition(
        method = "renderParticle",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Tessellator;draw()V"))
    private boolean pepesmending$drawLater(Tessellator tessellator) {
        return !ParticleBatch.isActive();
    }

    @WrapWithCondition(
        method = "renderParticle",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GlStateManager;disableBlend()V"))
    private boolean pepesmending$keepBlending() {
        return !ParticleBatch.isActive();
    }

}
