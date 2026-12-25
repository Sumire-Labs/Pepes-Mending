package com.sumirelabs.pepesmending.mixin.malisisdoors;

import org.spongepowered.asm.mixin.Mixin;

import net.malisis.doors.tileentity.ForcefieldTileEntity;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

/** Sends the size of a new force field to everyone nearby. Others saw only its first block until they rejoined. */
@Mixin(ForcefieldTileEntity.class)
public abstract class ForcefieldTileEntityMixin extends TileEntity {

    @Override
    public SPacketUpdateTileEntity getUpdatePacket() {
        return new SPacketUpdateTileEntity(pos, 0, getUpdateTag());
    }

    @Override
    public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity packet) {
        readFromNBT(packet.getNbtCompound());
    }

}
