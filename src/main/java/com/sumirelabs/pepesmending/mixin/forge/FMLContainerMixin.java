package com.sumirelabs.pepesmending.mixin.forge;

import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sumirelabs.pepesmending.forge.SavedRegistries;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.FMLContainer;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.RegistryManager;

/** Makes autosaves shorter. Forge collected and sorted the numbers of all blocks, items and so on for each one. */
@Mixin(value = FMLContainer.class, remap = false)
public abstract class FMLContainerMixin {

    @WrapOperation(
        method = "getDataForWriting",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraftforge/registries/RegistryManager;takeSnapshot(Z)Ljava/util/Map;"))
    private Map<ResourceLocation, ForgeRegistry.Snapshot> pepesmending$reuse(RegistryManager manager,
        boolean savingToDisc, Operation<Map<ResourceLocation, ForgeRegistry.Snapshot>> original) {
        return SavedRegistries.get(manager, () -> original.call(manager, savingToDisc));
    }

}
