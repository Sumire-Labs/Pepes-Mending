package com.sumirelabs.pepesmending.forge;

import java.util.List;

import com.sumirelabs.pepesmending.Reference;
import com.sumirelabs.pepesmending.mixin.minecraft.MinecraftAccessor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResourcePack;
import net.minecraftforge.fml.client.FMLClientHandler;

/**
 * Makes sure that the files in this mod's assets replace the broken ones of other mods.
 * <p>
 * Forge adds the assets of the mods in the order in which it finds their files, and sorts the mods by their
 * dependencies only after that. Asking to be loaded after another mod therefore makes no difference.
 */
public final class ResourceOrder {

    private ResourceOrder() {}

    /** Resource packs of the player still come later and win. */
    public static void putThisModLast() {
        List<IResourcePack> packs = ((MinecraftAccessor) Minecraft.getMinecraft()).pepesmending$getModResources();
        IResourcePack own = FMLClientHandler.instance().getResourcePackFor(Reference.MOD_ID);
        if (packs.remove(own)) packs.add(own);
    }

}
