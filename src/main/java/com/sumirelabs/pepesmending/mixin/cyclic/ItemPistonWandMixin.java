package com.sumirelabs.pepesmending.mixin.cyclic;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import com.lothrazar.cyclicmagic.item.ItemPistonWand;

import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;

/**
 * Fixes errors in the server's log each time a Piston Scepter pulls a block.
 * <p>
 * The client asks the server to pull the block, but the server tried to send that request to a server too.
 */
@Mixin(ItemPistonWand.class)
public abstract class ItemPistonWandMixin {

    @WrapWithCondition(
        method = "onItemUse",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraftforge/fml/common/network/simpleimpl/SimpleNetworkWrapper;sendToServer(Lnet/minecraftforge/fml/common/network/simpleimpl/IMessage;)V",
            remap = false))
    private boolean pepesmending$askFromClientOnly(SimpleNetworkWrapper network, IMessage request,
        @Local(argsOnly = true) World world) {
        return world.isRemote;
    }

}
