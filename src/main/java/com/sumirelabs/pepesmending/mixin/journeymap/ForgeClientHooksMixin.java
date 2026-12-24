package com.sumirelabs.pepesmending.mixin.journeymap;

import java.util.Collections;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import codechicken.lib.model.bakery.ModelErrorStateProperty;
import journeymap.common.helpers.ForgeClientHooks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.property.IExtendedBlockState;

/**
 * Stops JourneyMap from asking CodeChickenLib models for quads without the block data they need.
 * <p>
 * JourneyMap passes the plain block state. CodeChickenLib then logs a fatal error and returns the missing model, which
 * JourneyMap ignores anyway. Thermal Expansion blocks are affected.
 */
@Mixin(value = ForgeClientHooks.class, remap = false)
public abstract class ForgeClientHooksMixin {

    @Inject(method = "getQuads", at = @At("HEAD"), cancellable = true)
    private void pepesmending$skipIncompleteState(IBakedModel model, IBlockState state, EnumFacing side, BlockPos pos,
        CallbackInfoReturnable<List<BakedQuad>> cir) {
        if (state instanceof IExtendedBlockState extended
            && extended.getUnlistedNames().contains(ModelErrorStateProperty.ERROR_STATE)
            && extended.getValue(ModelErrorStateProperty.ERROR_STATE) == null) {
            cir.setReturnValue(Collections.emptyList());
        }
    }

}
