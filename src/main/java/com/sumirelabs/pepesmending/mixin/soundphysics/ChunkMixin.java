package com.sumirelabs.pepesmending.mixin.soundphysics;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.sonicether.soundphysics.Config;
import com.sonicether.soundphysics.world.WorldProxy;

import net.minecraft.block.state.IBlockState;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

/**
 * Tells Sound Physics about the changes it misses, which {@link SnapshotManagerMixin} relies on.
 * <p>
 * These are chunks that the server sends again because many of their blocks changed at once, and all changes if its
 * copy was turned on after the launch or a mod such as Depths Update replaces {@code setBlockState}. The low priority
 * number puts this before such mods.
 */
@Mixin(value = Chunk.class, priority = 500)
public abstract class ChunkMixin {

    @Shadow @Final private World world;
    @Shadow @Final public int x;
    @Shadow @Final public int z;

    @Inject(method = "setBlockState", at = @At("HEAD"))
    private void pepesmending$onBlockChanged(CallbackInfoReturnable<IBlockState> cir) {
        pepesmending$markChanged();
    }

    @Inject(method = "read", at = @At("HEAD"))
    private void pepesmending$onReceived(CallbackInfo ci) {
        pepesmending$markChanged();
    }

    @Unique
    private void pepesmending$markChanged() {
        if (world.isRemote && Config.useSnapshot) WorldProxy.markDirty(x, z);
    }

}
