package com.sumirelabs.pepesmending.mixin.minecraft;

import java.util.List;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;

/**
 * Gives dedicated servers {@code getLoadedEntityList} and {@code getProviderName}, see {@link EntityServerMixin}.
 * Galacticraft's Spider Queen and LibrarianLib use them.
 */
@Mixin(World.class)
public abstract class WorldServerMixin {

    @Shadow @Final public List<Entity> loadedEntityList;
    @Shadow protected IChunkProvider chunkProvider;

    @Unique(silent = true)
    public List<Entity> func_72910_y() {
        return loadedEntityList;
    }

    @Unique(silent = true)
    public String func_72827_u() {
        return chunkProvider.makeString();
    }

}
