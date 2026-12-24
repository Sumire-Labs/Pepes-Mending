package com.sumirelabs.pepesmending.mixin.loliasm;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

import net.minecraft.item.ItemStack;

/**
 * Fixes sudden disconnects when several players see the same item, for example a spell of Ars Magica 2.
 * <p>
 * LoliASM's {@code delayItemStackCapabilityInit} loads the extra data of an item when it is first needed. If that
 * happens while sending the item, the network threads of all players load the same data at the same time, which breaks
 * it. This lets one thread load the data while the others wait.
 */
@Mixin(value = ItemStack.class, priority = 1500)
public abstract class ItemStackMixin {

    /** LoliASM only adds the method if the option is on. */
    @WrapMethod(method = "initializeCapabilities", remap = false, require = 0)
    private void pepesmending$loadOnce(Operation<Void> original, @Share("markLoaded") LocalRef<Runnable> markLoaded) {
        // Mods may ask for the data while loading it. LoliASM tells them that there is none yet.
        if (Thread.holdsLock(this)) return;
        synchronized (this) {
            try {
                original.call();
            } finally {
                Runnable mark = markLoaded.get();
                if (mark != null) mark.run();
            }
        }
    }

    /** LoliASM marks the data as loaded before loading it, so other threads would use it too early. */
    @WrapOperation(
        method = "initializeCapabilities",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/item/ItemStack;initializedCapabilities:Z",
            opcode = Opcodes.PUTFIELD),
        remap = false,
        require = 0)
    private void pepesmending$markAfterLoading(ItemStack stack, boolean loaded, Operation<Void> original,
        @Share("markLoaded") LocalRef<Runnable> markLoaded) {
        markLoaded.set(() -> original.call(stack, loaded));
    }

}
