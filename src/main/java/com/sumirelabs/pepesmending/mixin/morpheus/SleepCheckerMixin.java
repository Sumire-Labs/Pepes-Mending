package com.sumirelabs.pepesmending.mixin.morpheus;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.World;

import com.sumirelabs.pepesmending.phantoms.RestedPlayers;

/** Lets everyone count as rested when Morpheus skips the night. It only changes the time and lets Minecraft do the rest. */
@Pseudo
@Mixin(targets = "net.quetzi.morpheus.helpers.SleepChecker", remap = false)
public abstract class SleepCheckerMixin {

    @Inject(
        method = "advanceToMorning",
        at = @At(
            value = "INVOKE",
            target = "Lnet/quetzi/morpheus/api/INewDayHandler;startNewDay()V",
            shift = At.Shift.AFTER))
    private void pepesmending$restEveryone(World world, CallbackInfo ci) {
        RestedPlayers.restEveryone(world);
    }

}
