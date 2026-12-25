package com.sumirelabs.pepesmending.mixin.valkyrienskies;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sumirelabs.pepesmending.valkyrienskies.ShipWorldCache;

import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;

/**
 * Makes brightness lookups and everything else that asks for the ships of a dimension faster.
 * <p>
 * For the brightness of every particle and entity in every frame, Valkyrien Skies wrote the name of the dimension's
 * class into a new text and searched it for the names of fake dimensions. Then it searched all capabilities of the
 * dimension for its own. Neither answer ever changes for a dimension.
 */
@Pseudo
@Mixin(targets = "org.valkyrienskies.mod.common.util.ValkyrienUtils", remap = false)
public abstract class ValkyrienUtilsMixin {

    @WrapMethod(method = "notInFakeWorldBlacklist")
    private static boolean pepesmending$rememberFakeWorlds(World world, Operation<Boolean> original) {
        ShipWorldCache cache = (ShipWorldCache) world;
        Boolean known = cache.pepesmending$isRealWorld();
        if (known == null) {
            known = original.call(world);
            cache.pepesmending$setRealWorld(known);
        }
        return known;
    }

    @WrapOperation(
        method = { "getPhysObjWorld", "getServerShipManager", "getPhysosLoadedInWorld" },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;getCapability(Lnet/minecraftforge/common/capabilities/Capability;Lnet/minecraft/util/EnumFacing;)Ljava/lang/Object;"),
        require = 0)
    private static Object pepesmending$rememberShipWorld(World world, Capability<?> capability, EnumFacing side,
                                                         Operation<Object> original) {
        ShipWorldCache cache = (ShipWorldCache) world;
        Object known = cache.pepesmending$getShipWorld();
        if (known == null) {
            known = original.call(world, capability, side);
            cache.pepesmending$setShipWorld(known);
        }
        return known;
    }

}
