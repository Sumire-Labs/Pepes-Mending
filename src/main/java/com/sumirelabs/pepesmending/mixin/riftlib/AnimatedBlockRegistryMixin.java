package com.sumirelabs.pepesmending.mixin.riftlib;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sumirelabs.pepesmending.minecraft.SectionBlocks;

import anightdazingzoroark.riftlib.block.AnimatedBlockRegistry;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

/**
 * Makes receiving chunks faster.
 * <p>
 * RiftLib looks at every single block of a new chunk to find animated ones. Skip the parts of the chunk without any.
 */
@Mixin(value = AnimatedBlockRegistry.class, remap = false)
public abstract class AnimatedBlockRegistryMixin {

    @WrapOperation(
        method = "scan",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/chunk/storage/ExtendedBlockStorage;isEmpty()Z",
            remap = true))
    private boolean pepesmending$skipWithoutAnimatedBlocks(ExtendedBlockStorage section, Operation<Boolean> isEmpty) {
        AnimatedBlockRegistry registry = (AnimatedBlockRegistry) (Object) this;
        return isEmpty.call(section) || !SectionBlocks.mayContain(section, registry::isRegistered);
    }

}
