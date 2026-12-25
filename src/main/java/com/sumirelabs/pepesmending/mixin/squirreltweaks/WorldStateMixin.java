package com.sumirelabs.pepesmending.mixin.squirreltweaks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sumirelabs.pepesmending.squirreltweaks.WorldState;

import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;

/**
 * Makes everything that is drawn a bit faster, above all windows with a lot of text.
 * <p>
 * For its headlights and Clearview Glass, SquirrelTweaks asked the world for its data at every draw call, and each time
 * all mods that store something in a world were asked one after another. The answer never changes for a world.
 */
@Pseudo
@Mixin(
    targets = { "anightdazingzoroark.squirreltweaks.client.clearview.ClearviewPassState",
        "anightdazingzoroark.squirreltweaks.client.headlight.HeadlightLighting" },
    remap = false)
public abstract class WorldStateMixin {

    @Unique private static WorldState pepesmending$last = new WorldState(null, null);

    @WrapOperation(
        method = "get",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;getCapability(Lnet/minecraftforge/common/capabilities/Capability;Lnet/minecraft/util/EnumFacing;)Ljava/lang/Object;"))
    private static Object pepesmending$rememberState(World world, Capability<?> capability, EnumFacing side,
        Operation<Object> original) {
        Object state = pepesmending$last.of(world);
        if (state == null) {
            state = original.call(world, capability, side);
            if (state != null) pepesmending$last = new WorldState(world, state);
        }
        return state;
    }

}
