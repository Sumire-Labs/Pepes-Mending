package com.sumirelabs.pepesmending.mixin.vintagefix;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Paths;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import org.apache.logging.log4j.LogManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.sumirelabs.pepesmending.Reference;

import net.minecraft.client.resources.DefaultResourcePack;

/**
 * Speeds up listing the assets of Minecraft and the mods, making every launch faster.
 * <p>
 * VintageFix opens one file after another as a file system and walks through its folders. This reads the tables of
 * contents of several files at once and finds the same paths.
 */
@Pseudo
@Mixin(targets = "org.embeddedt.vintagefix.dynamicresources.helpers.DefaultPackAdapter", remap = false)
public abstract class DefaultPackAdapterMixin {

    @WrapMethod(
        method = "getAllPaths(Lnet/minecraft/client/resources/DefaultResourcePack;Ljava/util/function/Predicate;)Ljava/util/Iterator;")
    private Iterator<String> pepesmending$listFast(DefaultResourcePack pack, Predicate<String> filter,
        Operation<Iterator<String>> original) {
        if (DefaultResourcePack.class.getClassLoader() instanceof URLClassLoader loader) {
            Set<String> paths = Stream.of(loader.getURLs())
                .parallel()
                .flatMap(url -> pepesmending$list(url).stream())
                .collect(Collectors.toSet());
            if (paths.contains("/assets/.mcassetsroot")) return paths.stream().filter(filter).iterator();
        }
        return original.call(pack, filter);
    }

    /** @return the files and folders below assets, with the folders that have no entry of their own */
    @Unique
    private static Set<String> pepesmending$list(URL url) {
        Set<String> paths = new HashSet<>();
        if (!"file".equals(url.getProtocol()) || url.getPath().endsWith("/")) return paths;
        try (ZipFile file = new ZipFile(Paths.get(url.toURI()).toFile())) {
            for (Enumeration<? extends ZipEntry> entries = file.entries(); entries.hasMoreElements();) {
                String name = entries.nextElement().getName();
                if (!name.startsWith("assets/")) continue;
                paths.add("/assets/");
                String path = name.endsWith("/") ? "/" + name.substring(0, name.length() - 1) : "/" + name;
                while (path.length() > "/assets".length() && paths.add(path)) {
                    path = path.substring(0, path.lastIndexOf('/'));
                }
            }
        } catch (IOException | URISyntaxException | RuntimeException e) {
            LogManager.getLogger(Reference.MOD_NAME).error("Could not list the assets in {}", url, e);
        }
        return paths;
    }

}
