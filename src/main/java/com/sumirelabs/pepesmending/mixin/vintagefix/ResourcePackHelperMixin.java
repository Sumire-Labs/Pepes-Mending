package com.sumirelabs.pepesmending.mixin.vintagefix;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.function.Predicate;
import java.util.stream.Stream;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import net.minecraft.client.resources.IResourcePack;
import net.minecraft.launchwrapper.Launch;

/**
 * Lists the files of Prompt's own resource pack, so that none of its textures are missing.
 * <p>
 * VintageFix lists the files of all resource packs to find the textures, but only knows the usual kinds of packs. For
 * others it searches the models that the blocks and items start with. That misses models which are only loaded by code,
 * and models with the same name as a texture, because it takes the name for the texture.
 */
@Pseudo
@Mixin(targets = "org.embeddedt.vintagefix.dynamicresources.ResourcePackHelper", remap = false)
public abstract class ResourcePackHelperMixin {

    @WrapMethod(
        method = "getAllPaths(Lnet/minecraft/client/resources/IResourcePack;Ljava/util/function/Predicate;)Ljava/util/Collection;")
    private static Collection<String> pepesmending$listPrompt(IResourcePack pack, Predicate<String> filter,
        Operation<Collection<String>> original) throws IOException {
        if (pack.getClass().getName().equals("zone.rong.prompt.asset.FetchedAssetPack")) {
            // Prompt downloads the assets of Create to this folder, and uses them as its own.
            Path root = Launch.minecraftHome.toPath().resolve("assetmover/assets/create");
            if (Files.isDirectory(root)) return pepesmending$list(root, "assets/prompt/", filter);
        }
        return original.call(pack, filter);
    }

    @Unique
    private static Collection<String> pepesmending$list(Path root, String prefix, Predicate<String> filter)
        throws IOException {
        try (Stream<Path> files = Files.walk(root)) {
            return files.filter(Files::isRegularFile)
                .map(file -> prefix + root.relativize(file).toString().replace('\\', '/'))
                .filter(filter)
                .toList();
        }
    }

}
