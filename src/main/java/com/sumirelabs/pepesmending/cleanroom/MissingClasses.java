package com.sumirelabs.pepesmending.cleanroom;

import java.lang.reflect.Field;
import java.util.Set;

/**
 * Forgets which classes are missing whenever jars are added to the class path, because the new ones may contain them.
 * <p>
 * Cleanroom remembers every class it didn't find. Forge clears that for the classes of each mod, but asks for them with
 * slashes instead of dots, so nothing is ever cleared. A class that is looked up before the mods are on the class path
 * then stays missing, and the game crashes once its mod needs it. CrankShaft does such lookups for the parent of every
 * class it sees, including Mixins that extend a class of another mod.
 */
final class MissingClasses {

    private MissingClasses() {}

    static Runnable forgetter(Class<?> foundation, ClassLoader loader) throws ReflectiveOperationException {
        Field cache = foundation.getDeclaredField("negativeResourceCache");
        cache.setAccessible(true);
        return () -> {
            try {
                ((Set<?>) cache.get(loader)).clear();
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        };
    }

}
