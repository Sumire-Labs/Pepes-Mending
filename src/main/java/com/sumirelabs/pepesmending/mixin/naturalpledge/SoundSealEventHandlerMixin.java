package com.sumirelabs.pepesmending.mixin.naturalpledge;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sumirelabs.pepesmending.naturalpledge.SealingBlocks;

import net.minecraft.client.Minecraft;
import net.minecraft.util.math.BlockPos;

/**
 * Raises the FPS where many sounds play, for example next to machines that break blocks.
 * <p>
 * For each sound, Natural Pledge looked at all 35,937 blocks around it to find ones that make it quieter. Most places
 * have none.
 */
@Pseudo
@Mixin(targets = "com.wiresegal.naturalpledge.common.block.dendrics.sealing.SoundSealEventHandler", remap = false)
public abstract class SoundSealEventHandlerMixin {

    @WrapOperation(
        method = "onPlaySound",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/util/math/BlockPos;getAllInBox(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/BlockPos;)Ljava/lang/Iterable;",
            remap = true))
    private Iterable<BlockPos> pepesmending$onlySealingBlocks(BlockPos from, BlockPos to,
                                                              Operation<Iterable<BlockPos>> original) {
        return SealingBlocks.between(Minecraft.getMinecraft().world, from, to);
    }

}
