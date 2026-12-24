package com.sumirelabs.pepesmending.mixin.traders;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.smileycorp.traders.common.entities.ai.EntityAITraderWander;

/**
 * Makes wandering traders wait between path searches.
 * <p>
 * A trader without a path searches for a new one every tick. When it can't get closer to its target, every search fails
 * or ends right away, so a single stuck trader takes several milliseconds of each tick.
 */
@Mixin(EntityAITraderWander.class)
public abstract class EntityAITraderWanderMixin {

    /** Ticks between searches. Walking a path usually takes longer, so moving traders don't notice. */
    @Unique private static final int PEPESMENDING$SEARCH_INTERVAL = 40;

    @Unique private int pepesmending$searchCooldown;

    /** The method does nothing but search, so it can be skipped as a whole. */
    @Inject(method = "updateTask", at = @At("HEAD"), cancellable = true)
    private void pepesmending$waitForNextSearch(CallbackInfo ci) {
        if (pepesmending$searchCooldown > 0) {
            pepesmending$searchCooldown--;
            ci.cancel();
        }
    }

    @Inject(
        method = "updateTask",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/pathfinding/PathNavigate;tryMoveToXYZ(DDDD)Z"))
    private void pepesmending$startCooldown(CallbackInfo ci) {
        pepesmending$searchCooldown = PEPESMENDING$SEARCH_INTERVAL;
    }

}
