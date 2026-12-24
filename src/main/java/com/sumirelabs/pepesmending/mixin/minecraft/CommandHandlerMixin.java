package com.sumirelabs.pepesmending.mixin.minecraft;

import java.util.Collections;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.minecraft.command.CommandHandler;

/**
 * Accepts commands that return null instead of an empty list of suggestions.
 * <p>
 * Commands of CoFH Core, CodeChickenLib, Galacticraft, MalisisCore and Mystcraft do that, which filled the log with
 * errors.
 */
@Mixin(CommandHandler.class)
public abstract class CommandHandlerMixin {

    @ModifyReturnValue(method = "getTabCompletions", at = @At("RETURN"))
    private List<String> pepesmending$neverNull(List<String> suggestions) {
        return suggestions == null ? Collections.emptyList() : suggestions;
    }

}
