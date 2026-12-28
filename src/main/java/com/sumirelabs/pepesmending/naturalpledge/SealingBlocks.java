package com.sumirelabs.pepesmending.naturalpledge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.sumirelabs.pepesmending.minecraft.SectionBlocks;

import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

/** Finds the blocks that can make a sound quieter. Only for the client. */
public final class SealingBlocks {

    private static final Class<?> SEALING = find("com.wiresegal.naturalpledge.api.sapling.ISealingBlock");
    /** Slabs count if the block they are made of does. Natural Pledge checks that itself. */
    private static final Class<?> SLAB = find("com.teamwizardry.librarianlib.features.base.block.BlockModSlab");

    private SealingBlocks() {}

    /** @return the positions Natural Pledge has to look at, in the order of {@link BlockPos#getAllInBox} */
    public static List<BlockPos> between(World world, BlockPos from, BlockPos to) {
        int firstX = from.getX() >> 4;
        int firstZ = from.getZ() >> 4;
        Chunk[][] chunks = new Chunk[(to.getX() >> 4) - firstX + 1][(to.getZ() >> 4) - firstZ + 1];
        boolean found = false;
        for (int x = 0; x < chunks.length; x++) {
            for (int z = 0; z < chunks[x].length; z++) {
                Chunk chunk = world.getChunk(firstX + x, firstZ + z);
                if (!mayContain(chunk)) continue;
                chunks[x][z] = chunk;
                found = true;
            }
        }
        if (!found) return Collections.emptyList();

        List<BlockPos> positions = new ArrayList<>();
        for (int z = from.getZ(); z <= to.getZ(); z++) {
            for (int y = from.getY(); y <= to.getY(); y++) {
                for (int x = from.getX(); x <= to.getX(); x++) {
                    Chunk chunk = chunks[(x >> 4) - firstX][(z >> 4) - firstZ];
                    if (chunk != null && isSealing(chunk.getBlockState(x, y, z).getBlock())) {
                        positions.add(new BlockPos(x, y, z));
                    }
                }
            }
        }
        return positions;
    }

    /** Looks at all heights, because Depths Update numbers the parts of a chunk in its own way. */
    private static boolean mayContain(Chunk chunk) {
        for (ExtendedBlockStorage section : chunk.getBlockStorageArray()) {
            if (section != Chunk.NULL_BLOCK_STORAGE && SectionBlocks.mayContain(section, SealingBlocks::isSealing)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isSealing(Block block) {
        return SEALING.isInstance(block) || SLAB.isInstance(block);
    }

    private static Class<?> find(String name) {
        try {
            return Class.forName(name);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }

}
