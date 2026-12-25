package com.sumirelabs.pepesmending.valkyrienskies;

import org.objectweb.asm.tree.ClassNode;

/** Removes the methods that take something of the client. Dedicated servers can't load a class that has them. */
public final class ClientMethods {

    private ClientMethods() {}

    public static void remove(ClassNode shared) {
        shared.methods.removeIf(method -> method.desc.contains("Lnet/minecraft/client/"));
    }

}
