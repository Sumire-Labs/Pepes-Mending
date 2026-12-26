package com.sumirelabs.pepesmending.mixin.codechickenlib;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.sumirelabs.pepesmending.codechickenlib.UnloadedChunks;

import codechicken.lib.world.WorldExtension;
import codechicken.lib.world.WorldExtensionManager;
import net.minecraft.world.World;

/**
 * Frees chunks that are unloaded without being saved.
 * <p>
 * CodeChickenLib still needs its data when a chunk is saved, which happens right after it is unloaded, so it dropped the
 * data only then. Chunks that were not saved stayed in memory until their world was unloaded, or forever. At the end of
 * the tick it is clear that no save follows.
 */
@Mixin(value = WorldExtensionManager.class, remap = false)
public abstract class WorldExtensionManagerMixin {

    @Shadow
    private static WorldExtension[] getExtensions(World world) {
        throw new AssertionError();
    }

    @Inject(method = "postTick", at = @At("TAIL"))
    private static void pepesmending$forgetUnloaded(World world, CallbackInfo ci) {
        for (WorldExtension extension : getExtensions(world)) {
            ((UnloadedChunks) extension).pepesmending$forgetUnloaded();
        }
    }

}
