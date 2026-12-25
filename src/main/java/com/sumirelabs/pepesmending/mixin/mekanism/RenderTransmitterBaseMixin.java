package com.sumirelabs.pepesmending.mixin.mekanism;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Cancellable;
import com.llamalad7.mixinextras.sugar.Local;
import com.sumirelabs.pepesmending.mekanism.LastSight;

import mekanism.client.render.transmitter.RenderTransmitterBase;
import mekanism.common.tile.transmitter.TileEntityTransmitter;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * Makes every frame faster near many pipes and cables.
 * <p>
 * To skip the contents of hidden ones, Mekanism looks for blocks between each of them and the player in every frame, up
 * to seven times. Do that at most ten times a second. The quick checks for the distance and the direction the player
 * faces come first and still run in every frame.
 */
@Mixin(value = RenderTransmitterBase.class, remap = false)
public abstract class RenderTransmitterBaseMixin {

    @WrapOperation(
        method = "shouldRenderTransmitterInterior",
        at = @At(
            value = "INVOKE",
            target = "Lmekanism/client/render/transmitter/RenderTransmitterBase;canSeePoint(Lmekanism/common/tile/transmitter/TileEntityTransmitter;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/BlockPos;)Z",
            ordinal = 0))
    private boolean pepesmending$reuseLastSight(RenderTransmitterBase<?> renderer, TileEntityTransmitter<?, ?, ?> pipe,
        Vec3d eyes, Vec3d center, BlockPos pos, Operation<Boolean> canSee,
        @Cancellable CallbackInfoReturnable<Boolean> cir) {
        LastSight sight = (LastSight) pipe;
        Boolean last = sight.pepesmending$getLastSight();
        if (last != null) {
            cir.setReturnValue(last);
            return last;
        }
        boolean inSight = canSee.call(renderer, pipe, eyes, center, pos);
        sight.pepesmending$setLastSight(inSight);
        return inSight;
    }

    /** The ends of the pipe, checked if its center is hidden. */
    @ModifyExpressionValue(
        method = "shouldRenderTransmitterInterior",
        at = @At(
            value = "INVOKE",
            target = "Lmekanism/client/render/transmitter/RenderTransmitterBase;canSeePoint(Lmekanism/common/tile/transmitter/TileEntityTransmitter;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/BlockPos;)Z",
            ordinal = 1))
    private boolean pepesmending$rememberVisibleEnd(boolean inSight,
        @Local(argsOnly = true) TileEntityTransmitter<?, ?, ?> pipe) {
        if (inSight) ((LastSight) pipe).pepesmending$setLastSight(true);
        return inSight;
    }

}
