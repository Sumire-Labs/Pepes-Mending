package com.sumirelabs.pepesmending.mixin.malisiscore;

import java.util.HashSet;
import java.util.Set;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.malisis.core.util.MBlockState;
import net.malisis.core.util.blockdata.BlockDataHandler;
import net.malisis.core.util.multiblock.MultiBlock;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.management.PlayerChunkMapEntry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.event.world.ChunkWatchEvent;

/**
 * Tells everyone nearby which blocks a newly placed multiblock is made of.
 * <p>
 * Only the player who placed it knew. To others, its blocks were solid and did nothing until the chunk was sent again.
 */
@Mixin(value = MultiBlock.class, remap = false)
public abstract class MultiBlockMixin {

    @Shadow
    public abstract Iterable<MBlockState> worldStates(IBlockAccess world, BlockPos origin);

    @Inject(method = "placeBlocks", at = @At("RETURN"))
    private void pepesmending$tellOthers(World world, BlockPos origin, IBlockState originState, boolean placeOrigin,
        CallbackInfo ci) {
        if (world.isRemote) return;

        Set<Chunk> chunks = new HashSet<>();
        for (MBlockState state : worldStates(world, origin)) chunks.add(world.getChunk(state.getPos()));

        for (Chunk chunk : chunks) {
            PlayerChunkMapEntry entry = ((WorldServer) world).getPlayerChunkMap()
                .getEntry(chunk.x, chunk.z);
            if (entry == null) continue;
            // MalisisCore's own way to send to everyone at once gives an empty message to all but the first player.
            for (EntityPlayerMP player : entry.getWatchingPlayers()) {
                BlockDataHandler.get()
                    .onChunkWatched(new ChunkWatchEvent.Watch(chunk, player));
            }
        }
    }

}
