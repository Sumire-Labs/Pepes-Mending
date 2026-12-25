package com.sumirelabs.pepesmending.mixin.mystcraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.xcompwiz.mystcraft.world.gen.feature.WorldGenLakesAdv;

import net.minecraft.util.math.BlockPos;

/**
 * Keeps the lakes of an age inside the chunks that are being generated.
 * <p>
 * Minecraft's own lakes are centered on the chosen position. Mystcraft's copy moves back along one axis only, so half of
 * them reached into the next chunk along the other one, which then had to be generated too.
 */
@Mixin(value = WorldGenLakesAdv.class, remap = false)
public abstract class WorldGenLakesAdvMixin {

    @ModifyVariable(method = "doGeneration", at = @At("HEAD"), argsOnly = true)
    private BlockPos pepesmending$center(BlockPos pos) {
        return pos.add(-8, 0, 0);
    }

}
