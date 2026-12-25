package com.sumirelabs.pepesmending.forge;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import org.apache.commons.io.FilenameUtils;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.sumirelabs.pepesmending.Reference;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementManager;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.JsonContext;
import net.minecraftforge.fml.common.FMLLog;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;

/**
 * Corrected versions of advancements that other mods ship broken or that another mod breaks.
 * <p>
 * Forge reads the advancements of a mod from its own file only, so ours lie in a folder of this mod, sorted by the mod
 * they belong to. Each one names the mods it is meant for in its conditions.
 */
public final class FixedAdvancements {

    private static final String FOLDER = "assets/" + Reference.MOD_ID + "/fixed_advancements";

    private FixedAdvancements() {}

    /** Adds ours before Forge reads those of the mods, as it skips the ones it already has. The world's still win. */
    public static void addTo(Map<ResourceLocation, Advancement.Builder> advancements) {
        ModContainer self = Loader.instance().getIndexedModList().get(Reference.MOD_ID);
        if (self == null) return;
        JsonContext context = new JsonContext(Reference.MOD_ID);
        CraftingHelper.findFiles(self, FOLDER, null, (folder, file) -> {
            String path = folder.relativize(file).toString().replace('\\', '/');
            if ("json".equals(FilenameUtils.getExtension(path))) {
                String[] name = FilenameUtils.removeExtension(path).split("/", 2);
                add(advancements, new ResourceLocation(name[0], name[1]), file, context);
            }
            return true;
        }, false, true);
    }

    private static void add(Map<ResourceLocation, Advancement.Builder> advancements, ResourceLocation name, Path file,
        JsonContext context) {
        if (advancements.containsKey(name)) return;
        try (Reader reader = Files.newBufferedReader(file)) {
            JsonObject json = JsonUtils.fromJson(CraftingHelper.GSON, reader, JsonObject.class);
            if (!CraftingHelper.processConditions(json, "conditions", context)) return;
            advancements.put(name, AdvancementManager.GSON.fromJson(json, Advancement.Builder.class));
        } catch (IOException | JsonParseException e) {
            FMLLog.log.warn("Could not correct the advancement {}", name, e);
        }
    }

}
