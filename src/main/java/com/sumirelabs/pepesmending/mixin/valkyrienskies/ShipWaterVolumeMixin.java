package com.sumirelabs.pepesmending.mixin.valkyrienskies;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.sugar.Local;
import com.sumirelabs.pepesmending.valkyrienskies.LoadedShips;

import net.minecraft.world.World;

/**
 * Makes everything in water faster while no ship is loaded.
 * <p>
 * For every block of water that an entity touches, Valkyrien Skies made several objects to look for a ship around it
 * that keeps the water out.
 */
@Pseudo
@Mixin(targets = "org.valkyrienskies.mod.common.ships.fluids.ShipWaterVolume", remap = false)
public abstract class ShipWaterVolumeMixin {

    @Inject(
        method = { "containsPoint",
            "isWorldFluidMasked(Lnet/minecraft/world/World;Lnet/minecraft/util/math/AxisAlignedBB;Lnet/minecraft/util/math/BlockPos;)Z" },
        at = @At("HEAD"),
        cancellable = true)
    private static void pepesmending$onlyWithShips(CallbackInfoReturnable<Boolean> cir,
                                                   @Local(argsOnly = true) World world) {
        if (LoadedShips.isEmpty(world)) cir.setReturnValue(false);
    }

}
