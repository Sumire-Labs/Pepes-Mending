package com.sumirelabs.pepesmending.mixin.journeymap;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import com.google.common.hash.Hashing;
import com.google.common.io.Files;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import journeymap.client.io.FileHandler;

/**
 * Keeps JourneyMap from unpacking its themes again at every launch.
 * <p>
 * It overwrites about 300 files at startup and looks up the real path of each of them three times, which is slow on
 * Windows. This first compares the files with those in the jar and only unpacks a theme when something differs.
 */
@Mixin(value = FileHandler.class, remap = false)
public abstract class FileHandlerMixin {

    @Shadow
    static String decodeUrlPath(String path) {
        throw new AssertionError();
    }

    @WrapMethod(method = "copyFromZip")
    private static boolean pepesmending$skipUnchanged(String zipPath, String folder, File target, boolean overwrite,
        Operation<Boolean> original) {
        return overwrite && pepesmending$isUnpacked(zipPath, folder, target)
            || original.call(zipPath, folder, target, overwrite);
    }

    @Unique
    private static boolean pepesmending$isUnpacked(String zipPath, String folder, File target) {
        boolean found = false;
        try (ZipFile zip = new ZipFile(decodeUrlPath(zipPath))) {
            for (ZipEntry entry : Collections.list(zip.entries())) {
                if (entry.isDirectory() || !entry.getName().startsWith(folder)) continue;
                File file = new File(target, entry.getName().substring(folder.length()));
                if (file.length() != entry.getSize()) return false;
                if (Files.asByteSource(file).hash(Hashing.crc32()).padToLong() != entry.getCrc()) return false;
                found = true;
            }
        } catch (IOException e) {
            return false; // JourneyMap handles the unusual cases.
        }
        return found;
    }

}
