package com.sumirelabs.pepesmending.mixin.traders;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.WorldServer;
import net.smileycorp.traders.common.WanderingTraderSpawner;

/**
 * Makes wandering traders as rare as in Minecraft 1.14 and later.
 * <p>
 * There, a trader who passed the daily chance of 25 to 75 % still only comes one time out of ten. The backport leaves
 * that out, so a new trader arrives about every two days, while the last one may not even have left yet.
 */
@Mixin(value = WanderingTraderSpawner.class, remap = false)
public abstract class WanderingTraderSpawnerMixin {

    @Unique private static final int PEPESMENDING$ONE_IN = 10;

    /** Counts as a failed try, so the chance for the next day goes up like in the newer versions. */
    @Inject(method = "spawn(Lnet/minecraft/world/WorldServer;)Z", at = @At("HEAD"), cancellable = true)
    private void pepesmending$oneInTen(WorldServer world, CallbackInfoReturnable<Boolean> cir) {
        if (world.rand.nextInt(PEPESMENDING$ONE_IN) != 0) cir.setReturnValue(false);
    }

}
