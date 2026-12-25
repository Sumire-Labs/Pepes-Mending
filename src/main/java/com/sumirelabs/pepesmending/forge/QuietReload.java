package com.sumirelabs.pepesmending.forge;

import net.minecraft.client.Minecraft;

/** The resource manager of the client, which can update its list of resource packs without reloading resources. */
public interface QuietReload {

    void pepesmending$updatePacks();

    static void updatePacks() {
        ((QuietReload) Minecraft.getMinecraft().getResourceManager()).pepesmending$updatePacks();
    }

}
