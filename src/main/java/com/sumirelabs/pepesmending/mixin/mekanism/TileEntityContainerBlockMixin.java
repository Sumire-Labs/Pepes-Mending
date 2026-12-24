package com.sumirelabs.pepesmending.mixin.mekanism;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import mekanism.api.Action;
import mekanism.api.IContainerTransaction;
import mekanism.common.tile.prefab.TileEntityContainerBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.fml.common.FMLCommonHandler;

/**
 * Stops machines from duplicating the items they eject.
 * <p>
 * Machines work on other threads. When something takes items out during that time, the machine gives nothing instead of
 * waiting. But ejectors, transporters and sorters simulate first, put the items into the chest, and don't look at what
 * the machine really gives. If it is busy at that last step, it keeps the items although the chest already has them.
 */
@Mixin(value = TileEntityContainerBlock.class, remap = false)
public abstract class TileEntityContainerBlockMixin implements IContainerTransaction {

    /** Waiting is safe on the server thread only. The machines never wait for it, and finish within the same tick. */
    @WrapMethod(
        method = "extractItem(IILnet/minecraft/util/EnumFacing;Lmekanism/api/Action;)Lnet/minecraft/item/ItemStack;")
    private ItemStack pepesmending$waitForMachine(int slot, int amount, EnumFacing side, Action action,
        Operation<ItemStack> original) {
        if (action.simulate() || !pepesmending$isServerThread()) return original.call(slot, amount, side, action);
        return callContainerTransaction(() -> original.call(slot, amount, side, action));
    }

    @Unique
    private static boolean pepesmending$isServerThread() {
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        return server != null && server.isCallingFromMinecraftThread();
    }

}
