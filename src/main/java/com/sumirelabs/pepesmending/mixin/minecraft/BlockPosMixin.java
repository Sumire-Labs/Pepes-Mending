package com.sumirelabs.pepesmending.mixin.minecraft;

import java.util.Collections;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.minecraft.util.math.BlockPos;

/**
 * Makes walking through an empty box end.
 * <p>
 * When a box ends before it starts, Minecraft returns its first block forever. Valkyrien Skies walks through the box
 * around each entity that moves, and that box is empty if the entity's position is not a number. One such entity froze
 * the server for good.
 */
@Mixin(BlockPos.class)
public abstract class BlockPosMixin {

    @ModifyReturnValue(
        method = { "getAllInBox(IIIIII)Ljava/lang/Iterable;", "getAllInBoxMutable(IIIIII)Ljava/lang/Iterable;" },
        at = @At("RETURN"))
    private static Iterable<BlockPos> pepesmending$allowEmpty(Iterable<BlockPos> box, int minX, int minY, int minZ,
        int maxX, int maxY, int maxZ) {
        return maxX < minX || maxY < minY || maxZ < minZ ? Collections.emptyList() : box;
    }

}
