package com.sumirelabs.pepesmending.phantoms;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/**
 * Lets everyone count as rested for Phantoms when enough players slept to skip the night.
 * <p>
 * Phantoms only resets the time without sleep of players who lie down in a bed themselves, so those who left the
 * sleeping to others kept getting phantoms.
 */
public final class RestedPlayers {

    private static final String TIME_WITHOUT_SLEEP = "ticksSinceLastSleep";

    private RestedPlayers() {}

    /** Call this when the night was skipped in a world. */
    public static void restEveryone(World world) {
        if (world.getMinecraftServer() == null) return;
        for (EntityPlayerMP player : world.getMinecraftServer()
            .getPlayerList()
            .getPlayers()) {
            NBTTagCompound data = player.getEntityData();
            // Only there if Phantoms is installed.
            if (data.hasKey(TIME_WITHOUT_SLEEP)) data.setLong(TIME_WITHOUT_SLEEP, 0);
        }
    }

}
