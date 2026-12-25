package com.sumirelabs.pepesmending.mixin.moreplanets;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.stevekung.moreplanets.planets.diona.dimension.WorldProviderDiona;
import com.stevekung.moreplanets.planets.nibiru.dimension.WorldProviderNibiru;

import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;

/**
 * Makes ticks shorter the more chunks are loaded.
 * <p>
 * For every chunk in each tick, SteveKunG's Lib posted an event for the weather of More Planets. Only two planets use
 * it.
 */
@Pseudo
@Mixin(targets = "com.stevekung.lib.utils.EventHooksCommon", remap = false)
public abstract class EventHooksCommonMixin {

    @Inject(method = "onWeatherTick", at = @At("HEAD"), cancellable = true)
    private static void pepesmending$onlyWhereUsed(WorldServer world, Chunk chunk, int x, int z, CallbackInfo ci) {
        Object planet = world.provider;
        if (!(planet instanceof WorldProviderDiona || planet instanceof WorldProviderNibiru)) ci.cancel();
    }

}
