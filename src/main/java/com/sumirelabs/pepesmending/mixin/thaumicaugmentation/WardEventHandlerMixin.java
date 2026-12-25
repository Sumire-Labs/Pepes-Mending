package com.sumirelabs.pepesmending.mixin.thaumicaugmentation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sumirelabs.pepesmending.thaumicaugmentation.WardedChunk;

import net.minecraft.util.EnumFacing;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.capabilities.Capability;

/**
 * Makes ticks shorter while many liquids flow.
 * <p>
 * Each tick asks for every block that is waiting for an update whether it is warded. For each of them all capabilities
 * of its chunk were searched for the wards, although they stay the same object.
 */
@Pseudo
@Mixin(targets = "thecodex6824.thaumicaugmentation.common.event.WardEventHandler", remap = false)
public abstract class WardEventHandlerMixin {

    @WrapOperation(
        method = "onWorldTick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/chunk/Chunk;getCapability(Lnet/minecraftforge/common/capabilities/Capability;Lnet/minecraft/util/EnumFacing;)Ljava/lang/Object;"))
    private Object pepesmending$rememberWards(Chunk chunk, Capability<?> capability, EnumFacing side,
                                              Operation<Object> original) {
        WardedChunk cache = (WardedChunk) chunk;
        Object wards = cache.pepesmending$getWards();
        if (wards == null) {
            wards = original.call(chunk, capability, side);
            cache.pepesmending$setWards(wards);
        }
        return wards;
    }

}
