package com.sumirelabs.pepesmending.mixin.oceanicexpanse;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;

import com.sirsquidly.oe.items.ItemBleak;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Fixes an error on dedicated servers when using Bleak. Only the client can show its particles. */
@Mixin(ItemBleak.class)
public abstract class ItemBleakMixin {

    @WrapWithCondition(
        method = "onItemUse",
        at = @At(
            value = "INVOKE",
            target = "Lcom/sirsquidly/oe/items/ItemBleak;spawnParticles(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;I)V",
            remap = false))
    private boolean pepesmending$showOnClientOnly(ItemBleak item,
        World world, BlockPos pos, int amount) {
        return world.isRemote;
    }

}
