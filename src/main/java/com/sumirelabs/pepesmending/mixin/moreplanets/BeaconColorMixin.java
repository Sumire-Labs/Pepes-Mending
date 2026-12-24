package com.sumirelabs.pepesmending.mixin.moreplanets;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.stevekung.moreplanets.blocks.BlockTintedGlass;
import com.stevekung.moreplanets.blocks.BlockTintedGlassPane;
import com.stevekung.moreplanets.moons.koentus.blocks.BlockGlowingHardenedIce;

import net.minecraft.item.EnumDyeColor;

/**
 * Fixes a crash of dedicated servers when one of these blocks is placed above a beacon.
 * <p>
 * Beacons ask the blocks above them for a color on the server too, but the wool colors that MorePlanets returns only
 * exist on the client. These are the colors that Minecraft's stained glass uses.
 */
@Mixin({ BlockTintedGlass.class, BlockTintedGlassPane.class, BlockGlowingHardenedIce.class })
public abstract class BeaconColorMixin {

    @Redirect(
        method = "getBeaconColorMultiplier",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/passive/EntitySheep;getDyeRgb(Lnet/minecraft/item/EnumDyeColor;)[F",
            remap = true),
        remap = false)
    private float[] pepesmending$useGlassColor(EnumDyeColor color) {
        return color.getColorComponentValues();
    }

}
