package com.sumirelabs.pepesmending.mixin.cloudworks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.sumirelabs.pepesmending.mekanism.SharedDescriptors;

/** Lets {@link QIOResourceDescriptorMixin} share descriptors while CloudWorks converts the recipes of all machines. */
@Pseudo
@Mixin(targets = "mekanism.cloudworks.common.CloudworksBootstrap", remap = false)
public abstract class CloudworksBootstrapMixin {

    @WrapMethod(method = "loadComplete")
    private static void pepesmending$shareDescriptors(Operation<Void> original) {
        SharedDescriptors.whileRunning(original::call);
    }

}
