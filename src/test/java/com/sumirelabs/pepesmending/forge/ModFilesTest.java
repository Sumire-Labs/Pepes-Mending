package com.sumirelabs.pepesmending.forge;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModFilesTest {

    @Test
    void sharesFilesUntilTheGameHasLoaded(@TempDir Path folder) throws IOException {
        Path jar = folder.resolve("mod.jar");
        try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(jar))) {
            zip.putNextEntry(new ZipEntry("assets/mod/recipes/a.json"));
        }

        FileSystem first = open(jar);
        assertTrue(ModFiles.isShared(first));
        assertSame(first, open(jar));

        // Someone else closed it.
        first.close();
        FileSystem second = open(jar);
        assertNotSame(first, second);
        assertTrue(Files.exists(second.getPath("/assets/mod/recipes/a.json")));

        ModFiles.closeAll();
        assertFalse(second.isOpen());
        try (FileSystem afterwards = open(jar)) {
            assertTrue(afterwards.isOpen());
            assertFalse(ModFiles.isShared(afterwards));
        }
    }

    private static FileSystem open(Path jar) {
        return ModFiles.open(jar, () -> {
            try {
                return FileSystems.newFileSystem(jar, (ClassLoader) null);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }

}
