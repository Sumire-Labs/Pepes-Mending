package com.sumirelabs.pepesmending.mixin.mekanism;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.sumirelabs.pepesmending.mekanism.ScreenTexture;

import mekanism.multiblockmachine.client.model.machine.ModelLargeSolarNeutronActivator;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

/**
 * Draws the screen with the part of its texture that {@link ScreenTexture} loads.
 * <p>
 * The model draws the same boxes with its other textures too, so they stay, and only the calls after binding the screen
 * texture get boxes of their own.
 */
@Mixin(value = ModelLargeSolarNeutronActivator.class, remap = false)
public abstract class ModelLargeSolarNeutronActivatorMixin extends ModelBase {

    /** The boxes of the screen, moved from (0, 504) and (24, 504) of 512x512 to the top left of 64x8. */
    @Unique private final ModelRenderer pepesmending$screen = new ModelRenderer(this).setTextureSize(64, 8)
        .setTextureOffset(0, 0)
        .addBox(9, -15, -23, 12, 8, 0)
        .setTextureOffset(24, 0)
        .addBox(9, -3, -23, 12, 8, 0);

    @ModifyExpressionValue(
        method = { "render", "renderBloom" },
        at = @At(
            value = "FIELD",
            target = "Lmekanism/multiblockmachine/client/model/machine/ModelLargeSolarNeutronActivator;screen:Lnet/minecraft/client/model/ModelRenderer;"),
        require = 2)
    private ModelRenderer pepesmending$useSmallTexture(ModelRenderer screen) {
        return pepesmending$screen;
    }

}
