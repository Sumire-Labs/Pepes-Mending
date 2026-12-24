package com.sumirelabs.pepesmending.mixin;

import java.util.List;
import java.util.Set;

import com.sumirelabs.pepesmending.cleanroom.ClassLoading;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import com.sumirelabs.pepesmending.valkyrienskies.ControlKeys;

import zone.rong.mixinbooter.service.ModDiscoverer;

/** Decides which patches apply. Avoid initializing game classes here. */
public class ModMixinConfigPlugin implements IMixinConfigPlugin {

    private String mixinPackage;

    @Override
    public void onLoad(String mixinPackage) {
        this.mixinPackage = mixinPackage;
        ClassLoading.speedUp(); // This is the earliest code of the mod.
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    /**
     * A patch whose target mod is missing never gets here, because its target class never loads. Only patches for
     * Minecraft classes or for two mods at once are listed.
     */
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        String patch = mixinClassName.substring(mixinPackage.length() + 1);
        return switch (patch) {
            case "bogosorter.RefillHandlerMixin" -> ModDiscoverer.isModPresent("flammpfeil.slashblade");
            case "expandedevents.ContainerEnchantmentMixin" -> ModDiscoverer.isModPresent("expandedevents");
            case "journeymap.ForgeClientHooksMixin" -> ModDiscoverer.isModPresent("codechickenlib");
            case "journeymap.MinecraftMixin" -> ModDiscoverer.isModPresent("journeymap");
            case "loliasm.ItemStackMixin" -> ModDiscoverer.isModPresent("loliasm");
            // OptiFine brings its own TextureMap.
            case "minecraft.TextureMapMixin" -> getClass().getClassLoader()
                .getResource("optifine/OptiFineForgeTweaker.class") == null;
            case "vintagefix.SimpleTextureMixin" -> ModDiscoverer.isModPresent("vintagefix");
            default -> true;
        };
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        if (mixinClassName.endsWith(".valkyrienskies.ShipControlsServerMixin")) ControlKeys.remove(targetClass);
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

}
