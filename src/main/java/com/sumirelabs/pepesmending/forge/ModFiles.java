package com.sumirelabs.pepesmending.forge;

import java.io.Closeable;
import java.nio.file.FileSystem;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import org.apache.commons.io.IOUtils;

/**
 * Keeps the mod files that were opened as file systems open until the game has loaded.
 * <p>
 * Forge and several mods search all mods for recipes and other files, and opened every jar again for each search. That
 * is slow, above all on Windows, where Java looks up the drive each time to find out whether it may write.
 */
public final class ModFiles {

    private static final Map<Path, FileSystem> OPEN = new HashMap<>();

    private static boolean loaded;

    private ModFiles() {}

    public static synchronized FileSystem open(Path file, Supplier<FileSystem> opener) {
        if (loaded) return opener.get();
        FileSystem files = OPEN.get(file);
        if (files == null || !files.isOpen()) OPEN.put(file, files = opener.get());
        return files;
    }

    /** Whether others may still use this file system, so that it must not be closed yet. */
    public static synchronized boolean isShared(Closeable files) {
        return OPEN.containsValue(files);
    }

    /** From here on, files are opened and closed for each search again. */
    public static synchronized void closeAll() {
        loaded = true;
        OPEN.values().forEach(IOUtils::closeQuietly);
        OPEN.clear();
    }

}
