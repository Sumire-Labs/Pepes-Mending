package com.sumirelabs.pepesmending.mixin.raids;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.MapStorage;

/**
 * Fixes raids outside the Overworld, which were forgotten in every tick.
 * <p>
 * The raids of a dimension were looked for among its own data, but new ones were put into the data of the whole world.
 * This also made every tick longer: each dimension looked for its file on the disk again.
 */
@Pseudo
@Mixin(targets = "net.smileycorp.raids.common.raid.WorldDataRaids", remap = false)
public abstract class WorldDataRaidsMixin {

    @Redirect(
        method = "getData",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/WorldServer;getMapStorage()Lnet/minecraft/world/storage/MapStorage;",
            remap = true))
    private static MapStorage pepesmending$keepInDimension(WorldServer world) {
        return world.getPerWorldStorage();
    }

}
