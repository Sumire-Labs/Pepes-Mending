package com.sumirelabs.pepesmending.valkyrienskies;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import net.minecraftforge.fml.common.Loader;

/**
 * Makes the movement of entities faster. After every step, Valkyrien Skies asked Forge for each block that the entity
 * is in whether Fluidlogged API is installed.
 */
public final class FluidloggedCheck {

    private static final String MOD_ID = "fluidlogged_api";

    private FluidloggedCheck() {}

    /** Replaces the question in the code that Valkyrien Skies added to the entity class. */
    public static void simplify(ClassNode entityClass) {
        for (MethodNode method : entityClass.methods) {
            if (!method.name.endsWith("$onEntityPostMove")) continue;
            for (AbstractInsnNode instruction : method.instructions.toArray()) {
                if (instruction instanceof MethodInsnNode call && call.name.equals("isModLoaded")
                    && call.getPrevious() instanceof LdcInsnNode modId
                    && MOD_ID.equals(modId.cst)) {
                    method.instructions.remove(modId);
                    method.instructions.set(
                        call,
                        new MethodInsnNode(
                            Opcodes.INVOKESTATIC,
                            Type.getInternalName(FluidloggedCheck.class),
                            "isInstalled",
                            "()Z",
                            false));
                }
            }
        }
    }

    public static boolean isInstalled() {
        return Answer.INSTALLED;
    }

    /** Forge doesn't know the mods yet when {@link #simplify} runs. */
    private static final class Answer {

        static final boolean INSTALLED = Loader.isModLoaded(MOD_ID);

    }

}
