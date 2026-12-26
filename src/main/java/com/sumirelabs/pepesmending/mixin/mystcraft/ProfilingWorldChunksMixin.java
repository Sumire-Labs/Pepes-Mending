package com.sumirelabs.pepesmending.mixin.mystcraft;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.IChunkLoader;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraft.world.gen.IChunkGenerator;

/**
 * Lets Mystcraft finish counting the blocks of a normal age, which it does once per world in a hidden dimension.
 * <p>
 * A chunk counts once the chunks around it are complete. When there were more than 80, Mystcraft dropped all that
 * nothing had used since the last tick. Those that a mod looks at on every tick piled up, and with 80 of them every new
 * chunk was dropped before its neighbors were there. The count stopped, but chunks were generated until the server was
 * restarted.
 * <p>
 * This keeps exactly the rows that are still needed.
 */
@Mixin(targets = "com.xcompwiz.mystcraft.world.profiling.WorldProviderMystDummy$ChunkProviderServerDummy")
public abstract class ProfilingWorldChunksMixin extends ChunkProviderServer {

    /** A new row completes the one before it, which lets the one before that count if its other neighbor is there. */
    @Unique private static final int pepesmending$ROWS_NEEDED = 3;

    @Shadow(remap = false) @Final private Set<Long> droppedChunksSet;

    private ProfilingWorldChunksMixin(WorldServer world, IChunkLoader loader, IChunkGenerator generator) {
        super(world, loader, generator);
    }

    @WrapMethod(method = "tick")
    private boolean pepesmending$dropCountedRows(Operation<Boolean> original) {
        droppedChunksSet.clear();
        int row = ((ProfilingWorldAccessor) world.provider).pepesmending$getRow();
        int firstRow = Math.max(row - pepesmending$ROWS_NEEDED, ProfilingWorldAccessor.pepesmending$getFirstRow());
        // Mods that look at the dropped rows later get an empty chunk, so they don't generate them again.
        ProfilingWorldAccessor.pepesmending$setFirstRow(firstRow);
        List<Chunk> counted = new ArrayList<>();
        for (Chunk chunk : loadedChunks.values()) {
            if (chunk.x < firstRow) counted.add(chunk);
        }
        for (Chunk chunk : counted) {
            chunk.onUnload();
            loadedChunks.remove(ChunkPos.asLong(chunk.x, chunk.z));
        }
        return false;
    }

}
