package com.sumirelabs.pepesmending.mixin.opencomputers;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

/**
 * Fixes nanomachines disconnecting their player again and again, Relays and wireless cards that can't connect, and 3D
 * printers that don't take ink.
 * <p>
 * These methods go through a list and stop at the first result. Since OpenComputers was ported to Scala 3, they forget
 * that result and answer as if there was none. The list of wireless devices then fails with an error.
 */
@Pseudo
@Mixin(
    targets = { "li.cil.oc.common.ToolDurabilityProviders$", "li.cil.oc.common.block.RobotAfterimage",
        "li.cil.oc.common.item.data.PrintData$", "li.cil.oc.common.tileentity.Print",
        "li.cil.oc.integration.util.ItemSearch$", "li.cil.oc.server.component.UpgradeDatabase",
        "li.cil.oc.util.InventoryUtils$", "li.cil.oc.util.RTree$NonLeaf" },
    remap = false)
public abstract class EarlyResultMixin {

    @ModifyExpressionValue(
        method = { "getDurability", "findMovingRobot", "inkValue", "isSideSolid(Lnet/minecraft/util/EnumFacing;)Z",
            "isInputFocused", "hoveredStack", "indexOf(Ljava/lang/String;I)I", "anyInventorySourceAt",
            "extractAnyFromInventory", "remove" },
        at = @At(value = "INVOKE", target = "Lscala/util/boundary$Break;value()Ljava/lang/Object;"))
    private Object pepesmending$keepResult(Object result, @Share("result") LocalRef<Object> kept) {
        kept.set(result);
        return result;
    }

    @Inject(
        method = { "getDurability", "findMovingRobot", "inkValue", "isSideSolid(Lnet/minecraft/util/EnumFacing;)Z",
            "isInputFocused", "hoveredStack", "indexOf(Ljava/lang/String;I)I", "anyInventorySourceAt",
            "extractAnyFromInventory", "remove" },
        at = @At("RETURN"),
        cancellable = true)
    private void pepesmending$returnResult(CallbackInfoReturnable<Object> cir,
        @Share("result") LocalRef<Object> kept) {
        if (kept.get() != null) cir.setReturnValue(kept.get());
    }

}
