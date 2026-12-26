package com.sumirelabs.pepesmending.mixin.codechickenlib;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.sumirelabs.pepesmending.codechickenlib.UnloadedChunks;

import codechicken.lib.world.ChunkExtension;
import codechicken.lib.world.WorldExtension;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

/** Remembers the unloaded chunks for {@link WorldExtensionManagerMixin}. */
@Mixin(value = WorldExtension.class, remap = false)
public abstract class WorldExtensionMixin implements UnloadedChunks {

    @Unique private final List<Chunk> pepesmending$unloaded = new ArrayList<>();

    @Shadow @Final public World world;
    @Shadow public HashMap<Chunk, ChunkExtension> chunkMap;

    @Inject(method = "unloadChunk", at = @At("RETURN"))
    private void pepesmending$remember(Chunk chunk, CallbackInfo ci) {
        if (!world.isRemote) pepesmending$unloaded.add(chunk);
    }

    @Override
    public void pepesmending$forgetUnloaded() {
        if (pepesmending$unloaded.isEmpty()) return;
        for (Chunk chunk : pepesmending$unloaded) {
            if (!chunk.isLoaded()) chunkMap.remove(chunk);
        }
        pepesmending$unloaded.clear();
    }

}
