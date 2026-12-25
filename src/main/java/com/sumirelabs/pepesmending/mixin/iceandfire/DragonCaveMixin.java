package com.sumirelabs.pepesmending.mixin.iceandfire;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.github.alexthe666.iceandfire.world.gen.WorldGenFireDragonCave;
import com.github.alexthe666.iceandfire.world.gen.WorldGenIceDragonCave;
import com.github.alexthe666.iceandfire.world.gen.WorldGenLightningDragonCave;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Halves the time the server stops for when a dragon cave is generated.
 * <p>
 * A cave places tens of thousands of blocks at once, first a solid shell and then the air inside. Each one also sent a
 * block update to its six neighbors. Now they are placed like Minecraft's own structures, without updates.
 */
@Mixin(
    value = { WorldGenFireDragonCave.class, WorldGenIceDragonCave.class, WorldGenLightningDragonCave.class },
    remap = false)
public abstract class DragonCaveMixin {

    @Redirect(
        method = { "createShell", "hollowOut" },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;)Z",
            remap = true))
    private boolean pepesmending$setWithoutUpdate(World world, BlockPos pos, IBlockState state) {
        return world.setBlockState(pos, state, 2);
    }

    @ModifyArg(
        method = "createShell",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;I)Z",
            remap = true))
    private int pepesmending$withoutUpdate(int flags) {
        return 2;
    }

}
