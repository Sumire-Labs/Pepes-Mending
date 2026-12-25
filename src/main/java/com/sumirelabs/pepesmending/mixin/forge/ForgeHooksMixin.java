package com.sumirelabs.pepesmending.mixin.forge;

import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.sumirelabs.pepesmending.forge.FixedAdvancements;

import net.minecraft.advancements.Advancement;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.ForgeHooks;

/** Fixes advancements of Baubley Heart Canisters and Galacticraft that didn't load. */
@Mixin(value = ForgeHooks.class, remap = false)
public abstract class ForgeHooksMixin {

    @Inject(method = "loadAdvancements(Ljava/util/Map;)Z", at = @At("HEAD"))
    private static void pepesmending$addFixedOnes(Map<ResourceLocation, Advancement.Builder> advancements,
        CallbackInfoReturnable<Boolean> cir) {
        FixedAdvancements.addTo(advancements);
    }

}
