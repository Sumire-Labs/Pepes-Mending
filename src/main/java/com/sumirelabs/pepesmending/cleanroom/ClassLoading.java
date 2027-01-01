package com.sumirelabs.pepesmending.cleanroom;

import java.io.IOException;
import java.net.URLClassLoader;

import net.minecraft.launchwrapper.Launch;

import com.sumirelabs.pepesmending.Reference;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Makes Cleanroom's class loader faster. Runs before the game classes load, so don't use them here. */
public final class ClassLoading {

    private static final Logger LOGGER = LogManager.getLogger(Reference.MOD_NAME);

    private ClassLoading() {}

    public static void speedUp() {
        URLClassLoader loader = Launch.classLoader;
        Class<?> foundation;
        try {
            foundation = Class.forName("top.outlands.foundation.boot.ActualClassLoader");
        } catch (ClassNotFoundException e) {
            return; // Forge
        }
        try {
            ModClassRemap.install(foundation, loader);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            LOGGER.warn("Can't skip renaming in mod classes, so starting takes a little longer", e);
        }
        try {
            SelectiveTransformer.install();
        } catch (ReflectiveOperationException | IOException | RuntimeException | LinkageError e) {
            LOGGER.warn("Can't keep coremods from reading every class, so starting takes a little longer", e);
        }
        try {
            SignedJars.install();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            LOGGER.warn("Can't shorten the manifests of signed mods, so starting takes a little longer", e);
        }
        Runnable forgetMissing = () -> {};
        try {
            forgetMissing = MissingClasses.forgetter(foundation, loader);
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOGGER.warn("Can't look again for classes that were missing before the mods were added", e);
        }
        try {
            ClassPathLookup.install(loader, forgetMissing);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            LOGGER.warn("Can't speed up finding classes, so starting takes a little longer", e);
        }
    }

}
