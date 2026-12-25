package com.sumirelabs.pepesmending.mixin.minecraft;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.sumirelabs.pepesmending.forge.ResourceOrder;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResourcePack;

/** Lets {@link ResourceOrder} change the order of the resources of Minecraft and the mods. */
@Mixin(Minecraft.class)
public interface MinecraftAccessor {

    @Accessor("defaultResourcePacks")
    List<IResourcePack> pepesmending$getModResources();

}
