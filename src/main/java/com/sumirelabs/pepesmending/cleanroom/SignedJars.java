package com.sumirelabs.pepesmending.cleanroom;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.JarURLConnection;
import java.net.URL;
import java.util.jar.JarFile;
import java.util.jar.Manifest;

/**
 * Speeds up loading classes from signed jars.
 * <p>
 * Cleanroom asks for the manifest with each class it loads, and Java copies all of it every time. In a signed jar that is
 * one digest per file, thousands in some mods. Java checks signatures with another copy, so this one can do without them.
 */
final class SignedJars {

    /** The manifest that Java copies. */
    private static Field manifestField;

    private SignedJars() {}

    static void install() throws ReflectiveOperationException {
        Field field = Class.forName("sun.net.www.protocol.jar.URLJarFile").getDeclaredField("superMan");
        field.setAccessible(true);
        manifestField = field;
    }

    /** Without an effect if anything goes wrong, because then loading is only slower. */
    static void dropDigests(URL jar) {
        if (manifestField == null) return;
        try {
            // Java keeps this file open and gives the same one to Cleanroom.
            JarFile file = ((JarURLConnection) jar.openConnection()).getJarFile();
            Manifest manifest = file.getManifest();
            if (manifest == null) return;
            manifest.getEntries().values()
                .removeIf(entry -> entry.keySet().stream().allMatch(name -> name.toString().endsWith("-Digest")));
            synchronized (file) {
                manifestField.set(file, manifest);
            }
        } catch (IOException | ReflectiveOperationException | RuntimeException ignored) {}
    }

}
