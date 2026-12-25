package com.sumirelabs.pepesmending.mixin.forge;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Stops generated blocks from generating the next chunk as well.
 * <p>
 * Many mods place blocks with updates while a chunk is being filled. At its border, the update loaded the neighbor
 * chunk only to tell a block there that something changed. Runs before MalisisCore, which does the same.
 */
@Mixin(value = World.class, priority = 500)
public abstract class WorldMixin {

    @Shadow
    public abstract boolean isBlockLoaded(BlockPos pos);

    @Inject(method = { "neighborChanged", "observedNeighborChanged" }, at = @At("HEAD"), cancellable = true)
    private void pepesmending$stayInLoadedChunks(BlockPos pos, Block changed, BlockPos changedPos, CallbackInfo ci) {
        if (ChunkAccessor.pepesmending$getPopulating() != null && !isBlockLoaded(pos)) ci.cancel();
    }

}
