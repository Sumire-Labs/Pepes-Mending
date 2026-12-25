package com.sumirelabs.pepesmending.mixin.mekanism;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.sumirelabs.pepesmending.mekanism.LastSight;

import mekanism.common.tile.multiblock.TileEntityThermalEvaporationController;

/**
 * Makes every frame faster near Thermal Evaporation Plants.
 * <p>
 * To skip the fluid inside, Mekanism looks for blocks between it and the player in every frame, for several points of
 * the fluid. Do that at most ten times a second, like {@link RenderTransmitterBaseMixin}.
 */
@Mixin(value = TileEntityThermalEvaporationController.class, remap = false)
public abstract class TileEntityThermalEvaporationControllerMixin {

    /** Only reached if there is fluid to draw. */
    @Inject(
        method = "shouldRenderInternalFluid",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;getPositionEyes(F)Lnet/minecraft/util/math/Vec3d;",
            remap = true),
        cancellable = true)
    private void pepesmending$reuseLastSight(CallbackInfoReturnable<Boolean> cir) {
        Boolean last = ((LastSight) this).pepesmending$getLastSight();
        if (last != null) cir.setReturnValue(last);
    }

    /** The view through the glass is only checked if the open top is hidden, so its result counts. */
    @ModifyExpressionValue(
        method = "shouldRenderInternalFluid",
        at = { @At(
            value = "INVOKE",
            target = "Lmekanism/common/tile/multiblock/TileEntityThermalEvaporationController;canSeeFluidFromTopOpening(Lmekanism/common/tile/multiblock/TileEntityThermalEvaporationController$FluidViewBounds;Lnet/minecraft/util/math/Vec3d;)Z"),
            @At(
                value = "INVOKE",
                target = "Lmekanism/common/tile/multiblock/TileEntityThermalEvaporationController;canSeeFluidThroughStructuralGlass(Lmekanism/common/tile/multiblock/TileEntityThermalEvaporationController$FluidViewBounds;Lnet/minecraft/util/math/Vec3d;)Z") })
    private boolean pepesmending$rememberSight(boolean inSight) {
        ((LastSight) this).pepesmending$setLastSight(inSight);
        return inSight;
    }

}
