package com.sumirelabs.pepesmending.mixin.valkyrienskies;

import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.client.particle.Particle;
import net.minecraft.world.World;

/** Tells which particles belong to a ship. */
@Pseudo
@Mixin(targets = "org.valkyrienskies.mod.client.particle.ShipParticleSpawner", remap = false)
public interface ShipParticleSpawnerInvoker {

    @Invoker("getShipParticles")
    static Map<Particle, ?> pepesmending$getShipParticles(World world) {
        throw new AssertionError();
    }

}
