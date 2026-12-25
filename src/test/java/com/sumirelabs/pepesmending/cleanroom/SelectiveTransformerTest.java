package com.sumirelabs.pepesmending.cleanroom;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Handle;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SelectiveTransformerTest {

    @Test
    void findsNamesBehindEveryKindOfConstant() {
        byte[] bytes = classUsing("net/minecraft/world/gen/layer/IntCache");
        assertTrue(uses(bytes, "net/minecraft/world/gen/layer/IntCache"));
        assertTrue(uses(bytes, "missing", "net/minecraft/world/gen/layer/IntCache"));
    }

    @Test
    void ignoresOtherNames() {
        byte[] bytes = classUsing("net/minecraft/world/gen/layer/IntCache");
        assertFalse(uses(bytes, "net/minecraft/world/gen/layer/IntCach"));
        assertFalse(uses(bytes, "net/minecraft/world/gen/layer/IntCache2"));
        assertFalse(uses(bytes, "net/minecraft/entity/item/EntityBoat", "missing"));
    }

    @Test
    void leavesUnreadableClassesToTheCoremod() {
        byte[] bytes = classUsing("net/minecraft/world/gen/layer/IntCache");
        assertTrue(uses(new byte[0], "missing"));
        assertTrue(uses(Arrays.copyOf(bytes, 60), "missing"));
        byte[] unknown = bytes.clone();
        unknown[10] = 99;
        assertTrue(uses(unknown, "missing"));
    }

    private static boolean uses(byte[] bytes, String... names) {
        return SelectiveTransformer.usesAny(
            bytes,
            Arrays.stream(names).map(name -> name.getBytes(StandardCharsets.US_ASCII)).toArray(byte[][]::new));
    }

    /** The name comes last, so everything before it has to be skipped correctly. */
    private static byte[] classUsing(String name) {
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        writer.visit(Opcodes.V1_8, Opcodes.ACC_PUBLIC, "test/Test", null, "java/lang/Object", null);
        writer.visitField(Opcodes.ACC_STATIC, "field", "I", null, null).visitEnd();
        MethodVisitor code = writer.visitMethod(Opcodes.ACC_STATIC, "test", "()V", null, null);
        code.visitCode();
        for (Object constant : new Object[] { 100000, 1.5F, 1L << 40, 2.5, "\u65E5\u672C\u8A9E" }) {
            code.visitLdcInsn(constant);
            code.visitInsn(constant instanceof Long || constant instanceof Double ? Opcodes.POP2 : Opcodes.POP);
        }
        code.visitFieldInsn(Opcodes.GETSTATIC, "test/Test", "field", "I");
        code.visitInsn(Opcodes.POP);
        Handle handle = new Handle(Opcodes.H_INVOKESTATIC, "test/Other", "link", "()V", true);
        code.visitInvokeDynamicInsn("dynamic", "()V", handle, org.objectweb.asm.Type.getMethodType("()V"), handle);
        code.visitMethodInsn(Opcodes.INVOKEINTERFACE, "test/Interface", "call", "()V", true);
        code.visitMethodInsn(Opcodes.INVOKESTATIC, name, "last", "()V", false);
        code.visitInsn(Opcodes.RETURN);
        code.visitMaxs(0, 0);
        code.visitEnd();
        writer.visitEnd();
        return writer.toByteArray();
    }

}
