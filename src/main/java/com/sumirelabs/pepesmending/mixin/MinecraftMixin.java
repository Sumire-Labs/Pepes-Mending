package com.sumirelabs.pepesmending.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.sumirelabs.pepesmending.PepesMending;
import com.sumirelabs.pepesmending.Reference;

import net.minecraft.client.Minecraft;

/** Client-only example. Mixin AP maps the method selector into the generated refmap. */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Shadow public int displayWidth;

    @Inject(method = "createDisplay", at = @At("HEAD"))
    private void onCreateDisplay(CallbackInfo ci) {
        PepesMending.LOGGER.info("{} client Mixin is active (width {})", Reference.MOD_NAME,
            displayWidth);
    }

}
