package com.sumirelabs.pepesmending.mixin;

import java.util.List;
import java.util.Set;

import com.sumirelabs.pepesmending.cleanroom.ClassLoading;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import com.sumirelabs.pepesmending.valkyrienskies.ClientMethods;
import com.sumirelabs.pepesmending.valkyrienskies.ControlKeys;
import com.sumirelabs.pepesmending.valkyrienskies.FluidloggedCheck;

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
     * Minecraft classes, for two mods at once or for certain versions of a mod are listed.
     */
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        String patch = mixinClassName.substring(mixinPackage.length() + 1);
        return switch (patch) {
            case "ae2.GuiContainerMixin" -> ModDiscoverer.isModPresent("appliedenergistics2");
            case "bogosorter.RefillHandlerMixin" -> ModDiscoverer.isModPresent("flammpfeil.slashblade");
            case "carryon.PickupHandlerMixin" -> ModDiscoverer.isModPresent("mekanism");
            case "expandedevents.ContainerEnchantmentMixin" -> ModDiscoverer.isModPresent("expandedevents");
            // Forge and old versions of Cleanroom call their listeners in another way.
            // With this property, Forge notes the mod in the log for each of them.
            case "cleanroom.EventBusMixin" -> !Boolean.getBoolean("fml.LogContext")
                && exists("net/minecraftforge/fml/common/eventhandler/EventListenerFactory.class");
            // JEI and old versions of HEI have no groups.
            case "hei.IngredientFilterMixin" -> exists("mezz/jei/ingredients/group/CollapsedGroupIngredient.class");
            // JourneyMap 5 does not have what these need.
            case "journeymap.FileHandlerMixin", "journeymap.MinecraftMixin" ->
                exists("journeymap/api/v2/client/ui/component/LayeredScreen.class");
            case "journeymap.ForgeClientHooksMixin" -> ModDiscoverer.isModPresent("codechickenlib");
            case "loliasm.ItemStackMixin", "loliasm.TextureAtlasSpriteAccessor" ->
                ModDiscoverer.isModPresent("loliasm");
            // OptiFine brings its own versions of these classes.
            case "minecraft.TextureMapMixin", "minecraft.TextureUtilMixin" ->
                !exists("optifine/OptiFineForgeTweaker.class");
            case "moreplanets.EventHooksCommonMixin" -> ModDiscoverer.isModPresent("moreplanets");
            case "roughlyenoughids.BlockStateContainerMixin" -> ModDiscoverer.isModPresent("jeid");
            case "slashblade.EntityPlayerMPMixin" -> ModDiscoverer.isModPresent("flammpfeil.slashblade");
            // Older versions of Sound Physics have no copy of the world.
            case "soundphysics.ChunkMixin" -> exists("com/sonicether/soundphysics/world/WorldProxy.class");
            case "stellarcore.DefaultResourcePackMixin" -> ModDiscoverer.isModPresent("stellar_core");
            case "thaumicaugmentation.ChunkMixin" -> ModDiscoverer.isModPresent("thaumicaugmentation");
            case "valkyrienskies.EntityMixin", "valkyrienskies.WorldMixin" ->
                ModDiscoverer.isModPresent("valkyrienskies");
            case "vintagefix.SimpleTextureMixin" -> ModDiscoverer.isModPresent("vintagefix");
            default -> true;
        };
    }

    private boolean exists(String classFile) {
        return getClass().getClassLoader().getResource(classFile) != null;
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
        if (mixinClassName.endsWith(".valkyrienskies.ValkyrienUtilsServerMixin")) ClientMethods.remove(targetClass);
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        if (mixinClassName.endsWith(".valkyrienskies.EntityMixin")) FluidloggedCheck.simplify(targetClass);
    }

}
