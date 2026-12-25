package com.sumirelabs.pepesmending.mixin.galacticraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemModelMesher;
import net.minecraft.client.renderer.block.statemap.DefaultStateMapper;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

/**
 * Fixes the missing textures of double slabs as items.
 * <p>
 * Galacticraft registers item models for its single slabs only, but picking a double slab gives the double one, and
 * The One Probe and AE2's facades show it. The items now look like the placed blocks.
 */
@Pseudo
@Mixin(targets = "micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore", remap = false)
public abstract class ClientProxyCoreMixin {

    @Inject(method = "registerInventoryJsons", at = @At("TAIL"))
    private static void pepesmending$registerDoubleSlabs(CallbackInfo ci) {
        Block slab = Block.REGISTRY.getObject(new ResourceLocation("galacticraftcore", "slab_gc_double"));
        Item item = Item.getItemFromBlock(slab);
        ItemModelMesher models = Minecraft.getMinecraft().getRenderItem().getItemModelMesher();
        new DefaultStateMapper().putStateModelLocations(slab)
            .forEach((state, model) -> models.register(item, slab.getMetaFromState(state), model));
    }

}
