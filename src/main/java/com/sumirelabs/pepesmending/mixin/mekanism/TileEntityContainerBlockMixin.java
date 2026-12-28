package com.sumirelabs.pepesmending.mixin.mekanism;

import java.util.function.Supplier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import mekanism.api.Action;
import mekanism.api.IContainerTransaction;
import mekanism.api.inventory.IInventorySlot;
import mekanism.common.tile.prefab.TileEntityContainerBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.items.ItemHandlerHelper;

/**
 * Stops machines from duplicating the items they eject, and from refusing items at random.
 * <p>
 * Machines work on other threads. When something takes items out during that time, the machine gives nothing instead of
 * waiting. But ejectors, transporters and sorters simulate first, put the items into the chest, and don't look at what
 * the machine really gives. If it is busy at that last step, it keeps the items although the chest already has them.
 * <p>
 * It also takes nothing during that time, even if it has room. Pipes that always come right after the machine are
 * refused nearly every time, and transporters then wait longer and longer before they try again.
 */
@Mixin(value = TileEntityContainerBlock.class, remap = false)
public abstract class TileEntityContainerBlockMixin implements IContainerTransaction {

    @Shadow
    protected abstract boolean canInsertItem(IInventorySlot slot, ItemStack stack, EnumFacing side);

    /** Waiting is safe on the server thread only. The machines never wait for it, and finish within the same tick. */
    @WrapMethod(
        method = "extractItem(IILnet/minecraft/util/EnumFacing;Lmekanism/api/Action;)Lnet/minecraft/item/ItemStack;")
    private ItemStack pepesmending$waitForMachine(int slot, int amount, EnumFacing side, Action action,
        Operation<ItemStack> original) {
        if (action.simulate() || !pepesmending$isServerThread()) return original.call(slot, amount, side, action);
        return callContainerTransaction(() -> original.call(slot, amount, side, action));
    }

    /** Pipes simulate first, so this has to wait then too. */
    @WrapOperation(
        method = "insertItem(ILnet/minecraft/item/ItemStack;Lnet/minecraft/util/EnumFacing;Lmekanism/api/Action;)Lnet/minecraft/item/ItemStack;",
        at = @At(
            value = "INVOKE",
            target = "Lmekanism/common/tile/prefab/TileEntityContainerBlock;tryCallContainerTransaction(Ljava/util/function/Supplier;Ljava/util/function/Supplier;)Ljava/lang/Object;"))
    private Object pepesmending$waitWithItems(TileEntityContainerBlock machine, Supplier<Object> insert,
        Supplier<Object> refuse, Operation<Object> original, int slot, ItemStack stack, EnumFacing side,
        Action action) {
        Supplier<Object> whenBusy = () -> pepesmending$isServerThread()
            && pepesmending$hasRoom(machine.getInventorySlot(slot, side), stack, side)
                ? callContainerTransaction(insert)
                : refuse.get();
        return original.call(machine, insert, whenBusy);
    }

    /** Keeps pipes from waiting for full machines. The machine may be changing the slot, so this is only a guess. */
    @Unique
    private boolean pepesmending$hasRoom(IInventorySlot slot, ItemStack stack, EnumFacing side) {
        if (slot == null || !canInsertItem(slot, stack, side)) return false;
        ItemStack current = slot.getStack();
        return current.isEmpty()
            || current.getCount() < slot.getLimit(stack) && ItemHandlerHelper.canItemStacksStack(current, stack);
    }

    @Unique
    private static boolean pepesmending$isServerThread() {
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        return server != null && server.isCallingFromMinecraftThread();
    }

}
