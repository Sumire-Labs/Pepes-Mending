package com.sumirelabs.pepesmending.mixin.hei;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import mezz.jei.config.Config;

/**
 * Turns on HEI's own option to start on another thread, so the main menu does not wait for it.
 * <p>
 * The option is off by default, and HEI writes that into every config file. Changing only the default would do nothing
 * for existing files, so the file is ignored.
 */
@Mixin(value = Config.class, remap = false)
public abstract class ConfigMixin {

    /** JEI and older versions of HEI do not have the option. They start as usual. */
    @ModifyReturnValue(method = "isStartInBackground", at = @At("RETURN"), require = 0)
    private static boolean pepesmending$startInBackground(boolean original) {
        return true;
    }

}
