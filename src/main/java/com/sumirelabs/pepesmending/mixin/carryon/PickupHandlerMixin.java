package com.sumirelabs.pepesmending.mixin.carryon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import mekanism.common.block.BlockBounding;
import mekanism.common.util.SecurityUtils;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import tschipp.carryon.common.carry.PickupHandler;

/** Keeps players from carrying away machines of Mekanism that they may not open. They can't break them either. */
@Mixin(value = PickupHandler.class, remap = false)
public abstract class PickupHandlerMixin {

    @ModifyExpressionValue(
        method = "tryPickUpBlock",
        at = @At(
            value = "INVOKE",
            target = "Ltschipp/carryon/common/carry/PickupHandler;canCarryGeneral(Lnet/minecraft/entity/player/EntityPlayerMP;)Z"))
    private static boolean pepesmending$checkAccess(boolean canCarry, EntityPlayerMP player, BlockPos pos,
        World world) {
        if (!canCarry) return false;

        // Large machines fill the space around them with blocks that take the machine with them.
        BlockPos machine = BlockBounding.getMainBlockPos(world, pos);
        if (SecurityUtils.canAccess(player, world.getTileEntity(machine == null ? pos : machine))) return true;

        // Without sneaking, the click goes on to the machine, which says this itself.
        if (player.isSneaking()) SecurityUtils.displayNoAccess(player);
        return false;
    }

}
