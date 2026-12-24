package com.sumirelabs.pepesmending.mixin.valkyrienskies;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/**
 * Fixes ships that stay frozen in a dimension until the server restarts.
 * <p>
 * The physics thread of a dimension starts before its list of ships is ready. If it is too fast, it finds nothing and
 * dies.
 */
@Pseudo
@Mixin(targets = "org.valkyrienskies.mod.common.util.multithreaded.VSWorldPhysicsLoop", remap = false)
public abstract class VSWorldPhysicsLoopMixin {

    /** The list is ready within a few ticks. If it still fails after this many, something else is wrong. */
    @Unique private static final int PEPESMENDING$MAX_FAILURES = 1000;

    @Unique private int pepesmending$failures;

    @WrapOperation(
        method = "run",
        at = @At(
            value = "INVOKE",
            target = "Lorg/valkyrienskies/mod/common/util/multithreaded/VSWorldPhysicsLoop;physicsTick(D)V"))
    private void pepesmending$waitForShips(@Coerce Object loop, double seconds, Operation<Void> original) {
        try {
            original.call(loop, seconds);
            pepesmending$failures = 0;
        } catch (NullPointerException e) {
            if (++pepesmending$failures > PEPESMENDING$MAX_FAILURES) throw e;
        }
    }

}
