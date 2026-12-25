package com.sumirelabs.pepesmending.mekanism;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import mekanism.api.qio.resource.QIOResourceDescriptor;

/** The descriptors made while CloudWorks converts all recipes, by everything they are made from. */
public final class SharedDescriptors {

    /** Only set during that time. */
    private static volatile Map<List<Object>, QIOResourceDescriptor> known;

    private SharedDescriptors() {}

    public static void whileRunning(Runnable conversion) {
        known = new ConcurrentHashMap<>();
        try {
            conversion.run();
        } finally {
            known = null;
        }
    }

    /** Null if nothing is being converted. */
    public static Map<List<Object>, QIOResourceDescriptor> known() {
        return known;
    }

}
