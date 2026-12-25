package com.sumirelabs.pepesmending.mixin.valkyrienskies;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

/**
 * Makes ticks shorter the more entities there are.
 * <p>
 * Several times per tick and entity, Valkyrien Skies searched a list for the class of the entity and all classes above
 * it.
 */
@Pseudo
@Mixin(
    targets = "org.valkyrienskies.mod.common.capability.anchored_mount.ImplCapabilityShipAnchoredMount",
    remap = false)
public abstract class AnchoredMountMixin {

    @Unique private static final Map<Class<?>, Boolean> pepesmending$aligned = new ConcurrentHashMap<>();
    @Unique private static final Map<Class<?>, Boolean> pepesmending$collides = new ConcurrentHashMap<>();

    @WrapMethod(method = "isAlignedEntity")
    private static boolean pepesmending$rememberAligned(Class<?> entityClass, Operation<Boolean> original) {
        Boolean known = pepesmending$aligned.get(entityClass);
        if (known == null) {
            known = original.call(entityClass);
            pepesmending$aligned.put(entityClass, known);
        }
        return known;
    }

    @WrapMethod(method = "allowsCollisionsAndGravity")
    private static boolean pepesmending$rememberCollides(Class<?> entityClass, Operation<Boolean> original) {
        Boolean known = pepesmending$collides.get(entityClass);
        if (known == null) {
            known = original.call(entityClass);
            pepesmending$collides.put(entityClass, known);
        }
        return known;
    }

    @Inject(method = "registerAlignedEntity", at = @At("RETURN"))
    private static void pepesmending$forget(Class<?> entityClass, boolean collides, CallbackInfo ci) {
        pepesmending$aligned.clear();
        pepesmending$collides.clear();
    }

}
