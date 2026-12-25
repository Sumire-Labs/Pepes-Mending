package com.sumirelabs.pepesmending.mixin.valkyrienskies;

import java.util.Collection;
import java.util.Map;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.World;

/**
 * Stops the physics simulation in dimensions without ships.
 * <p>
 * Every loaded dimension simulated an empty scene all the time, which used up CPU time on a server without a single
 * ship.
 */
@Pseudo
@Mixin(targets = "org.valkyrienskies.mod.common.physics.physx.PhysXWorldBackend", remap = false)
public abstract class PhysXWorldBackendMixin {

    /** What is left of the last ship. It gets released in one more update. */
    @Shadow @Final private Map<?, ?> collisionObjects;

    @Inject(method = "update", at = @At("HEAD"), cancellable = true)
    private void pepesmending$skipEmptyScene(World world, Collection<?> ships, double seconds, CallbackInfo ci) {
        if (ships.isEmpty() && collisionObjects.isEmpty()) ci.cancel();
    }

}
