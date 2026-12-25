package com.sumirelabs.pepesmending.mixin.mekanism;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.sumirelabs.pepesmending.mekanism.ExtraTick;

import mekanism.common.tile.prefab.TileEntityBasicBlock;

/** Sends the state of a machine to the players in its window once per game tick, not in every {@link ExtraTick}. */
@Mixin(value = TileEntityBasicBlock.class, remap = false)
public abstract class TileEntityBasicBlockMixin {

    @ModifyExpressionValue(
        method = "doRestrictedTick",
        at = @At(
            value = "FIELD",
            opcode = Opcodes.GETFIELD,
            target = "Lmekanism/common/tile/prefab/TileEntityBasicBlock;doAutoSync:Z"))
    private boolean pepesmending$syncOnce(boolean doAutoSync) {
        return doAutoSync && !ExtraTick.isRunning();
    }

}
