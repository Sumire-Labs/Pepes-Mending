package com.sumirelabs.pepesmending.mixin.mekeng;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.util.ResourceLocation;

/**
 * Fixes powered gas buses and interfaces showing up as purple and black cubes on their cable.
 * <p>
 * The models of their glowing lights only name AE2's fluid ones as their parent. AE2 loads those with its own model
 * loader, and normal models can't inherit from them, so the parts now use the fluid ones directly.
 */
@Pseudo
@Mixin(
    targets = { "com.mekeng.github.common.part.PartGasExportBus", "com.mekeng.github.common.part.PartGasImportBus",
        "com.mekeng.github.common.part.PartGasInterface", "com.mekeng.github.common.part.PartGasStorageBus" },
    remap = false)
public abstract class GasPartModelsMixin {

    @WrapOperation(
        method = "<clinit>",
        at = @At(value = "NEW", target = "(Ljava/lang/String;Ljava/lang/String;)Lnet/minecraft/util/ResourceLocation;"))
    private static ResourceLocation pepesmending$useFluidLights(String mod, String path,
        Operation<ResourceLocation> original) {
        if (path.endsWith("_on") || path.endsWith("_has_channel"))
            return original.call("appliedenergistics2", path.replace("gas_", "fluid_"));
        return original.call(mod, path);
    }

}
