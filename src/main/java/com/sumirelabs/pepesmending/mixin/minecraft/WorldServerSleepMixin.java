package com.sumirelabs.pepesmending.mixin.minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.sumirelabs.pepesmending.phantoms.RestedPlayers;

/** Lets everyone count as rested when Minecraft skips the night, which is also how Quark's improved sleeping does it. */
@Mixin(WorldServer.class)
public abstract class WorldServerSleepMixin {

    @Inject(method = "wakeAllPlayers", at = @At("RETURN"))
    private void pepesmending$restEveryone(CallbackInfo ci) {
        RestedPlayers.restEveryone((World) (Object) this);
    }

}
