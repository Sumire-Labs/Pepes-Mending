package com.sumirelabs.pepesmending.mixin.mekanism;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import mekanism.common.network.PacketDataRequest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.WorldServer;

/**
 * Shows machines as what they are to players who may not open them.
 * <p>
 * When a machine is placed, the game of everyone nearby asks for its data. Mekanism ignores players without access, so
 * they saw every factory as a Smelting Factory until they rejoined. This gives away nothing new: a chunk is sent with all
 * data of its machines, no matter who may open them.
 */
@Mixin(value = PacketDataRequest.class, remap = false)
public abstract class PacketDataRequestMixin {

    @WrapOperation(
        method = "lambda$onMessage$1",
        at = @At(
            value = "INVOKE",
            target = "Lmekanism/common/util/SecurityUtils;canAccess(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/tileentity/TileEntity;)Z"))
    private boolean pepesmending$answerEveryoneNearby(EntityPlayer player, TileEntity tile,
        Operation<Boolean> original) {
        return original.call(player, tile) || pepesmending$hasChunk(player, tile);
    }

    @Unique
    private static boolean pepesmending$hasChunk(EntityPlayer player, TileEntity tile) {
        return ((WorldServer) player.world).getPlayerChunkMap()
            .isPlayerWatchingChunk((EntityPlayerMP) player, tile.getPos().getX() >> 4, tile.getPos().getZ() >> 4);
    }

}
