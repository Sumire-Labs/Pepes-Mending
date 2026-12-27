package com.sumirelabs.pepesmending.mixin.hammerlib;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.World;
import net.minecraftforge.event.world.BlockEvent;

/**
 * Keeps HammerLib from leaving invisible copies of blocks behind.
 * <p>
 * It creates the tile entity of a placed block if there is none yet. Carry On asks whether it may place a block before
 * it does so. The tile entity then belongs to no block: nothing ever removes it, so it keeps running until the server
 * restarts. Those of machines also keep their place in IndustrialCraft's energy network, which refuses the real one.
 */
@Pseudo
@Mixin(targets = "com.zeitheron.hammercore.event.vanilla.TileHandler", remap = false)
public abstract class TileHandlerMixin {

    @Inject(method = "placeBlock", at = @At("HEAD"), cancellable = true)
    private static void pepesmending$waitForBlock(BlockEvent.PlaceEvent event, CallbackInfo ci) {
        World world = event.getWorld();
        if (world.getBlockState(event.getPos()).getBlock() != event.getPlacedBlock().getBlock()) ci.cancel();
    }

}
