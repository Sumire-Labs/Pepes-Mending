package com.sumirelabs.pepesmending.mixin.modularui;

import java.util.List;

import net.minecraft.util.text.TextFormatting;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.cleanroommc.modularui.api.MCHelper;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/**
 * Fixes the name of the mod being shown twice in the tooltips of backpacks and other windows made with ModularUI.
 * <p>
 * ModularUI adds the name itself and only leaves that to the mod Mod Name Tooltip. Other mods add it too, such as
 * Celeritas Extra.
 */
@Mixin(value = MCHelper.class, remap = false)
public abstract class MCHelperMixin {

    @WrapOperation(
        method = "getItemToolTip",
        at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z"))
    private static boolean pepesmending$addModNameOnce(List<String> tooltip, Object modName,
        Operation<Boolean> original) {
        String name = TextFormatting.getTextWithoutFormattingCodes((String) modName);
        // the first line is the name of the item, which can be the same as that of its mod
        for (int i = 1; i < tooltip.size(); i++) {
            if (name.equals(TextFormatting.getTextWithoutFormattingCodes(tooltip.get(i)))) return false;
        }
        return original.call(tooltip, modName);
    }

}
