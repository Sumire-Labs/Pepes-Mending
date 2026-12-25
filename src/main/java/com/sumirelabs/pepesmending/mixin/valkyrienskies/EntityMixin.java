package com.sumirelabs.pepesmending.mixin.valkyrienskies;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.entity.Entity;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityDispatcher;

/**
 * Makes ticks shorter the more entities there are.
 * <p>
 * Valkyrien Skies needs two of its capabilities several times per tick for every entity. Each time it searched all
 * capabilities of the entity, although an entity never gets other ones.
 */
@Mixin(Entity.class)
public abstract class EntityMixin {

    @Unique private Object pepesmending$draggable;
    @Unique private Object pepesmending$anchoredMount;

    @WrapOperation(
        method = "getCapability",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraftforge/common/capabilities/CapabilityDispatcher;getCapability(Lnet/minecraftforge/common/capabilities/Capability;Lnet/minecraft/util/EnumFacing;)Ljava/lang/Object;"),
        remap = false)
    private Object pepesmending$rememberShipCapabilities(CapabilityDispatcher capabilities, Capability<?> capability,
                                                         EnumFacing side, Operation<Object> original) {
        if (capability == ShipCapabilitiesAccessor.pepesmending$draggable()) {
            if (pepesmending$draggable == null) {
                pepesmending$draggable = original.call(capabilities, capability, side);
            }
            return pepesmending$draggable;
        }
        if (capability == ShipCapabilitiesAccessor.pepesmending$anchoredMount()) {
            if (pepesmending$anchoredMount == null) {
                pepesmending$anchoredMount = original.call(capabilities, capability, side);
            }
            return pepesmending$anchoredMount;
        }
        return original.call(capabilities, capability, side);
    }

}
