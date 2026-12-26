package com.sumirelabs.pepesmending.mixin.phantoms;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Lets phantoms come as late and as rarely as their config says.
 * <p>
 * Forge sends its tick events twice per tick, at the start and at the end. Phantoms handles both, so it counts the time
 * since a player last slept, and the time until phantoms try to spawn, twice as fast.
 */
@Pseudo
@Mixin(targets = "net.smileycorp.phantoms.common.CommonProxy", remap = false)
public abstract class CommonProxyMixin {

    @Inject(method = "playerTick", at = @At("HEAD"), cancellable = true)
    private static void pepesmending$countOnce(TickEvent.PlayerTickEvent event, CallbackInfo ci) {
        if (event.phase == TickEvent.Phase.START) ci.cancel();
    }

    @Inject(method = "worldTick", at = @At("HEAD"), cancellable = true)
    private static void pepesmending$trySpawnOnce(TickEvent.WorldTickEvent event, CallbackInfo ci) {
        if (event.phase == TickEvent.Phase.START) ci.cancel();
    }

}
