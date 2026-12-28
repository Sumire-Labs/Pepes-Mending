package com.sumirelabs.pepesmending.mixin.valkyrienskies;

import java.util.concurrent.atomic.AtomicInteger;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/**
 * Makes looking up blocks faster on the client.
 * <p>
 * While an entity updates, Valkyrien Skies hides water inside ships from it. For every block that anything looked up,
 * it asked whether the current thread is doing that, which is slow in threads with many such values. Most of the time
 * no thread is.
 */
@Pseudo
@Mixin(targets = "org.valkyrienskies.mod.common.ships.fluids.ShipWaterVolume", remap = false)
public abstract class ShipWaterVolumeMaskMixin {

    /** How many calls of all threads are hiding water right now. */
    @Unique private static final AtomicInteger pepesmending$masked = new AtomicInteger();

    /** Versions before 2.3.1 don't hide water this way. */
    @WrapMethod(method = "runWithMaskedEntityFluidReads", require = 0)
    private static void pepesmending$count(Runnable action, Operation<Void> original) {
        pepesmending$masked.incrementAndGet();
        try {
            original.call(action);
        } finally {
            pepesmending$masked.decrementAndGet();
        }
    }

    @WrapOperation(
        method = "isEntityFluidReadMasked",
        at = @At(value = "INVOKE", target = "Ljava/lang/ThreadLocal;get()Ljava/lang/Object;"),
        require = 0)
    private static Object pepesmending$askOnlyIfAny(ThreadLocal<Integer> depth, Operation<Object> original) {
        return pepesmending$masked.get() == 0 ? (Object) 0 : original.call(depth);
    }

}
