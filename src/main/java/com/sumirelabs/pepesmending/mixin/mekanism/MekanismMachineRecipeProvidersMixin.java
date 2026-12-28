package com.sumirelabs.pepesmending.mixin.mekanism;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.sumirelabs.pepesmending.mekanism.SortingFactory;

import mekanism.api.processing.MachinePort;

/** Tells {@link ItemGroupPortMixin} which factory the input slots belong to. */
@Mixin(targets = "mekanism.common.tile.prefab.MekanismMachineRecipeProviders", remap = false)
public abstract class MekanismMachineRecipeProvidersMixin {

    @ModifyReturnValue(method = "getFactoryPorts", at = @At("RETURN"))
    private static List<MachinePort> pepesmending$setFactory(List<MachinePort> ports, @Coerce Object factory) {
        for (MachinePort port : ports) {
            if (port.role() == MachinePort.Role.INPUT && port instanceof SortingFactory.Port input) {
                input.pepesmending$setFactory((SortingFactory) factory);
            }
        }
        return ports;
    }

}
