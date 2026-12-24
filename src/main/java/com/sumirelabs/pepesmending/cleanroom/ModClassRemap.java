package com.sumirelabs.pepesmending.cleanroom;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.ListIterator;
import java.util.Map;

import net.minecraft.launchwrapper.IClassTransformer;
import net.minecraft.launchwrapper.Launch;
import net.minecraftforge.fml.common.asm.transformers.DeobfuscationTransformer;

/**
 * Skips renaming obfuscated names in mod classes, which never contain any.
 * <p>
 * The original also recomputes the stack sizes of each class. Some coremods leave wrong ones behind and only work
 * because of that, so every class that was changed since it was read still goes through the original.
 */
public final class ModClassRemap extends DeobfuscationTransformer {

    /** The classes as they were read from the jars. */
    private final Map<String, byte[]> read;

    private ModClassRemap(Map<String, byte[]> read) {
        this.read = read;
    }

    @SuppressWarnings("unchecked")
    static void install(Class<?> foundation, ClassLoader loader) throws ReflectiveOperationException {
        Field cache = foundation.getDeclaredField("resourceCache");
        cache.setAccessible(true);
        IClassTransformer replacement = new ModClassRemap((Map<String, byte[]>) cache.get(loader));
        // This runs while the list is iterated, so only swap the entry.
        ListIterator<IClassTransformer> transformers = Launch.classLoader.getTransformers().listIterator();
        while (transformers.hasNext()) {
            if (transformers.next().getClass() == DeobfuscationTransformer.class) transformers.set(replacement);
        }
    }

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (bytes != null && isModClass(name) && isModClass(transformedName) && Arrays.equals(bytes, read.get(name))) {
            return bytes;
        }
        return super.transform(name, transformedName, bytes);
    }

    /** Obfuscated classes have no package, and the classes of Forge and Cleanroom refer to them. */
    static boolean isModClass(String name) {
        String dotted = name.replace('/', '.');
        return dotted.indexOf('.') >= 0 && !dotted.startsWith("net.minecraft.") && !dotted.startsWith("net.minecraftforge.")
            && !dotted.startsWith("com.cleanroommc.");
    }

}
