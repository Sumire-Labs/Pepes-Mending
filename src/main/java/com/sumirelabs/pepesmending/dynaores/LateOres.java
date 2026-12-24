package com.sumirelabs.pepesmending.dynaores;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.sumirelabs.pepesmending.Reference;

import net.minecraftforge.fml.common.Loader;

/**
 * Names of the ores that Dynamic Raw Ores found after the models were loaded, kept from the last start.
 * <p>
 * This start then loads their models together with all others. A wrong or missing name is harmless: a name too many
 * loads an unused model, and a name too few makes the game reload its resources once.
 */
public final class LateOres {

    public static final Logger LOGGER = LogManager.getLogger(Reference.MOD_NAME);

    private static final Path FILE = Loader.instance().getConfigDir().toPath().resolve("pepesmending/late_raw_ores.txt");

    private static Set<String> names;

    private LateOres() {}

    public static Set<String> get() {
        if (names == null) names = read();
        return names;
    }

    public static void update(Set<String> newNames) {
        if (newNames.equals(get())) return;
        names = newNames;
        try {
            Files.createDirectories(FILE.getParent());
            Files.write(FILE, newNames);
        } catch (IOException e) {
            LOGGER.warn("Could not save {}. The next start will reload all resources again.", FILE, e);
        }
    }

    private static Set<String> read() {
        if (!Files.exists(FILE)) return Collections.emptySet();
        try {
            Set<String> result = new TreeSet<>(Files.readAllLines(FILE));
            result.remove("");
            return result;
        } catch (IOException e) {
            LOGGER.warn("Could not read {}", FILE, e);
            return Collections.emptySet();
        }
    }

}
