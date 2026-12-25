package com.sumirelabs.pepesmending.mixin.soundphysics;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sonicether.soundphysics.utils.SnapshotManager;
import com.sonicether.soundphysics.world.ClonedClientWorld;
import com.sonicether.soundphysics.world.WorldProxy;

import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.util.math.BlockPos;

/**
 * Fixes short freezes every second and at every chunk border.
 * <p>
 * Sound Physics works on a copy of the chunks around the player and copied all of them again each time, 64 by default.
 * Keep those that didn't change since the last copy, as it already does after a block changed. {@link ChunkMixin} makes
 * sure that it knows of every change.
 */
@Mixin(value = SnapshotManager.class, remap = false)
public abstract class SnapshotManagerMixin {

    @WrapOperation(
        method = "doRefresh",
        at = @At(
            value = "INVOKE",
            target = "Lcom/sonicether/soundphysics/world/WorldProxy;refresh(Lnet/minecraft/client/multiplayer/WorldClient;Lnet/minecraft/util/math/BlockPos;JI)V"))
    private void pepesmending$keepUnchangedChunks(WorldClient world, BlockPos origin, long tick, int radius,
        Operation<Void> copyAll) {
        ClonedClientWorld last = WorldProxy.getSnapshot();
        if (last == null) {
            copyAll.call(world, origin, tick, radius);
        } else {
            WorldProxy.refreshIncremental(last, world, origin, tick, radius, WorldProxy.consumeDirtyChunks());
        }
    }

}
