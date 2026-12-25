package com.sumirelabs.pepesmending.mixin.valkyrienskies;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;

/**
 * Makes ticks shorter the more items lie around.
 * <p>
 * Each tick searched all capabilities of every item on the ground, because Valkyrium floats. Whether an item floats
 * never changes. In single player, the game and its server both ask.
 */
@Pseudo
@Mixin(targets = "org.valkyrienskies.addon.world.util.LevitationUtil", remap = false)
public abstract class LevitationUtilMixin {

    @Unique private static final Set<Item> pepesmending$heavy = ConcurrentHashMap.newKeySet();

    @WrapOperation(
        method = "addEntityLevitationEffects",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/item/ItemStack;getCapability(Lnet/minecraftforge/common/capabilities/Capability;Lnet/minecraft/util/EnumFacing;)Ljava/lang/Object;"))
    private static Object pepesmending$rememberHeavy(ItemStack stack, Capability<?> capability, EnumFacing side,
                                                     Operation<Object> original) {
        Item item = stack.getItem();
        if (pepesmending$heavy.contains(item)) return null;
        Object lift = original.call(stack, capability, side);
        if (lift == null) pepesmending$heavy.add(item);
        return lift;
    }

}
