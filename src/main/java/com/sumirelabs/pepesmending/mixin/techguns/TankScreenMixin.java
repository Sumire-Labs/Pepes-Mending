package com.sumirelabs.pepesmending.mixin.techguns;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyReceiver;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.fluids.FluidStack;
import techguns.gui.ChemLabGui;
import techguns.gui.MetalPressGui;
import techguns.gui.OreDrillGui;
import techguns.gui.ReactionChamberGui;

/**
 * Draws the fluids in the tanks of machines in their color.
 * <p>
 * Techguns only draws the texture. Fluids with a gray texture get their color separately, like water with Ocean
 * API, so they stayed gray.
 */
@Mixin(value = { ChemLabGui.class, MetalPressGui.class, OreDrillGui.class, ReactionChamberGui.class }, remap = false)
public abstract class TankScreenMixin {

    /** The screens ask for the fluid only to find its texture, right before they draw it. */
    @ModifyReceiver(
        method = "drawGuiContainerBackgroundLayer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraftforge/fluids/FluidStack;getFluid()Lnet/minecraftforge/fluids/Fluid;",
            remap = false),
        remap = true)
    private FluidStack pepesmending$useFluidColor(FluidStack fluid) {
        int color = fluid.getFluid().getColor(fluid);
        GlStateManager.color((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F, 1F);
        return fluid;
    }

    @Inject(
        method = "drawGuiContainerBackgroundLayer",
        at = @At(
            value = "INVOKE",
            target = "drawFluidWithTesselator(Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;IIIII)V",
            shift = At.Shift.AFTER,
            remap = false),
        remap = true)
    private void pepesmending$resetColor(CallbackInfo ci) {
        GlStateManager.color(1F, 1F, 1F, 1F);
    }

}
