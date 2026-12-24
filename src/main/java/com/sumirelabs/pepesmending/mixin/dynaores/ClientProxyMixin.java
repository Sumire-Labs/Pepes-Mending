package com.sumirelabs.pepesmending.mixin.dynaores;

import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.sumirelabs.pepesmending.dynaores.LateOres;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ModelBakery;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.resource.IResourceType;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.smileycorp.dynaores.client.ClientProxy;
import net.smileycorp.dynaores.common.Constants;
import net.smileycorp.dynaores.common.data.OreEntry;
import net.smileycorp.dynaores.common.data.OreHandler;

/**
 * Avoids the second reload of all textures and models at startup.
 * <p>
 * Dynamic Raw Ores registers its models in post-init, because mods can add ores until then, and reloads everything to
 * load them. Its own ore cache avoids that, but only a command creates it, it goes stale when mods change, and it turns
 * ore detection off: names such as oreNetherGold are then unknown, and raw ores move ahead of real ores in the ore
 * dictionary. This keeps the detection and registers the models in time for the normal load instead. Only ores that
 * show up later than on the last start still need the reload.
 */
@Mixin(value = ClientProxy.class, remap = false)
public abstract class ClientProxyMixin {

    /** Ores known when the models were loaded. */
    @Unique private final Set<String> pepesmending$earlyOres = new HashSet<>();

    /** The mod registers this early only while its ore cache is active. */
    @ModifyExpressionValue(
        method = { "onModelRegister", "onBlockColorRegister", "onItemColorRegister" },
        at = @At(
            value = "INVOKE",
            target = "Lnet/smileycorp/dynaores/common/data/OreCacheLoader;isActive()Z"),
        require = 3)
    private boolean pepesmending$registerEarly(boolean cacheActive) {
        return true;
    }

    /** The maps behind these calls are not thread-safe. An entry lost here would stay without a model. */
    @ModifyExpressionValue(
        method = { "onModelRegister", "onBlockColorRegister", "onItemColorRegister", "postInit" },
        at = @At(value = "INVOKE", target = "Ljava/util/Collection;parallelStream()Ljava/util/stream/Stream;"),
        require = 4)
    private Stream<OreEntry> pepesmending$registerInOrder(Stream<OreEntry> ores) {
        return ores.sequential();
    }

    @Inject(method = "onModelRegister", at = @At("TAIL"))
    private void pepesmending$loadLateModels(ModelRegistryEvent event, CallbackInfo ci) {
        pepesmending$earlyOres.addAll(OreHandler.INSTANCE.getOreNames());
        if (pepesmending$earlyOres.isEmpty()) return;
        // The items of late ores do not exist yet. Any raw ore can carry their models.
        Item carrier = OreHandler.INSTANCE.getOres().iterator().next().getItem();
        for (String name : LateOres.get()) {
            ModelBakery.registerItemVariants(
                carrier,
                new ModelResourceLocation(Constants.locStr(name + ".raw_ore")),
                new ModelResourceLocation(Constants.locStr(name + "_block.raw_ore")));
        }
    }

    @WrapWithCondition(
        method = "postInit",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraftforge/fml/client/FMLClientHandler;refreshResources([Lnet/minecraftforge/client/resource/IResourceType;)V"))
    private boolean pepesmending$needsReload(FMLClientHandler client, IResourceType... types) {
        Set<String> lateOres = new TreeSet<>(OreHandler.INSTANCE.getOreNames());
        lateOres.removeAll(pepesmending$earlyOres);
        if (lateOres.isEmpty()) {
            LateOres.update(lateOres);
            return false;
        }

        boolean loaded = !pepesmending$earlyOres.isEmpty() && LateOres.get().containsAll(lateOres);
        LateOres.update(lateOres);
        if (!loaded) {
            LateOres.LOGGER.info("Reloading resources for late raw ores: {}", lateOres);
            return true;
        }
        // The models are loaded, but the blocks were registered after they were assigned to block states.
        Minecraft.getMinecraft().getBlockRendererDispatcher().getBlockModelShapes().reloadModels();
        return false;
    }

}
