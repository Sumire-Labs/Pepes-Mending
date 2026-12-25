package com.sumirelabs.pepesmending.mixin.randomthings;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sumirelabs.pepesmending.mekanism.ExtraTickable;

import lumien.randomthings.entitys.EntityTimeAccelerator;
import net.minecraft.entity.Entity;
import net.minecraft.util.ITickable;
import net.minecraft.world.World;

/** Lets the Time in a Bottle speed up Mekanism's machines, which only tick once per game tick otherwise. */
@Mixin(EntityTimeAccelerator.class)
public abstract class EntityTimeAcceleratorMixin extends Entity {

    private EntityTimeAcceleratorMixin(World world) {
        super(world);
    }

    @WrapOperation(
        method = "onEntityUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ITickable;update()V"))
    private void pepesmending$tickMekanism(ITickable tile, Operation<Void> original) {
        if (!world.isRemote && tile instanceof ExtraTickable machine) machine.pepesmending$extraTick();
        else original.call(tile);
    }

}
