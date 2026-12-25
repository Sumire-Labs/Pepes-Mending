package com.sumirelabs.pepesmending.mixin.minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.network.Packet;
import net.minecraft.network.play.server.SPacketCustomSound;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.ServerWorldEventHandler;

/**
 * Fixes sounds that a mod never registered, which caused errors instead of playing on a dedicated server.
 * <p>
 * Sounds are sent as a number. Those of Crimson Revelations, Bundles, Mutant Creatures and others have none, and the
 * client can't handle that. So the server sends their name instead, like the command {@code /playsound} does.
 */
@Mixin(ServerWorldEventHandler.class)
public abstract class ServerWorldEventHandlerMixin {

    @ModifyArg(
        method = "playSoundToAllNearExcept",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/management/PlayerList;sendToAllNearExcept(Lnet/minecraft/entity/player/EntityPlayer;DDDDILnet/minecraft/network/Packet;)V"))
    private Packet<?> pepesmending$sendName(Packet<?> packet, @Local(argsOnly = true) SoundEvent sound,
        @Local(argsOnly = true) SoundCategory category, @Local(argsOnly = true, ordinal = 0) double x,
        @Local(argsOnly = true, ordinal = 1) double y, @Local(argsOnly = true, ordinal = 2) double z,
        @Local(argsOnly = true, ordinal = 0) float volume, @Local(argsOnly = true, ordinal = 1) float pitch) {
        if (sound == null || SoundEvent.REGISTRY.getIDForObject(sound) >= 0) return packet;
        String name = ((SoundEventAccessor) sound).pepesmending$getName().toString();
        return new SPacketCustomSound(name, category, x, y, z, volume, pitch);
    }

}
