package com.sumirelabs.pepesmending.valkyrienskies;

import java.util.function.Supplier;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InvokeDynamicInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/** Removes the key bindings from Valkyrien Skies' ship controls. Dedicated servers don't have the class for them. */
public final class ControlKeys {

    private static final String KEY_BINDING = "Lnet/minecraft/client/settings/KeyBinding;";

    private ControlKeys() {}

    /** Turns each {@code NodeKeyHandler.someKey::isKeyDown} into {@link #notPressed()}. */
    public static void remove(ClassNode controls) {
        for (MethodNode method : controls.methods) {
            for (AbstractInsnNode instruction : method.instructions.toArray()) {
                if (instruction instanceof InvokeDynamicInsnNode reference
                    && reference.desc.startsWith("(" + KEY_BINDING + ")")) {
                    removeKey(method, reference);
                    method.instructions.set(
                        reference,
                        new MethodInsnNode(
                            Opcodes.INVOKESTATIC,
                            Type.getInternalName(ControlKeys.class),
                            "notPressed",
                            "()Ljava/util/function/Supplier;",
                            false));
                }
            }
        }
    }

    /** Reading the key is the first of a few instructions in front of the reference. The others check it for null. */
    private static void removeKey(MethodNode method, AbstractInsnNode reference) {
        boolean found = false;
        for (AbstractInsnNode previous = reference.getPrevious(); !found; previous = reference.getPrevious()) {
            found = previous.getOpcode() == Opcodes.GETSTATIC;
            method.instructions.remove(previous);
        }
    }

    /** Only the client asks which keys are held down. */
    public static Supplier<Boolean> notPressed() {
        return () -> false;
    }

}
