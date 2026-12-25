package com.sumirelabs.pepesmending.mixin.cloudworks;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sumirelabs.pepesmending.mekanism.SharedDescriptors;

import mekanism.api.qio.resource.QIOResourceDescriptor;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

/**
 * Speeds up converting the recipes of all machines for CloudWorks at startup.
 * <p>
 * Each item in a recipe gets a descriptor. Making one reads and writes the item several times to check that nothing gets
 * lost, and the same items appear again and again. Descriptors never change, so equal items can share one.
 */
@Mixin(value = QIOResourceDescriptor.class, remap = false)
public abstract class QIOResourceDescriptorMixin {

    @WrapOperation(
        method = "of",
        at = @At(
            value = "NEW",
            target = "(Lnet/minecraft/util/ResourceLocation;Ljava/lang/String;IJLnet/minecraft/nbt/NBTTagCompound;)Lmekanism/api/qio/resource/QIOResourceDescriptor;"))
    private static QIOResourceDescriptor pepesmending$share(ResourceLocation codec, String family, int version,
        long storageUnits, NBTTagCompound payload, Operation<QIOResourceDescriptor> original) {
        Map<List<Object>, QIOResourceDescriptor> known = SharedDescriptors.known();
        if (known == null) return original.call(codec, family, version, storageUnits, payload);
        QIOResourceDescriptor descriptor = known.get(Arrays.asList(codec, family, version, storageUnits, payload));
        if (descriptor == null) {
            descriptor = original.call(codec, family, version, storageUnits, payload);
            // Others are refused right after this.
            if (descriptor.isResolved()) {
                known.put(Arrays.asList(codec, family, version, storageUnits, payload.copy()), descriptor);
            }
        }
        return descriptor;
    }

}
