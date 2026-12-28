package com.sumirelabs.pepesmending.cleanroom;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.function.Consumer;

import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

import com.google.common.base.Throwables;

import net.minecraftforge.fml.common.eventhandler.ASMEventHandler;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventBus;
import net.minecraftforge.fml.common.eventhandler.IEventExceptionHandler;
import net.minecraftforge.fml.common.eventhandler.IEventListener;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

/**
 * Sends an event to one fixed list of listeners.
 * <p>
 * Forge walks through the list and Java has to look up twice per listener what to call. With over a hundred listeners
 * for each living entity in each tick, that costs more than most listeners do. A subclass is generated for the list
 * instead, with one line per listener. Java knows each of them in advance there and can merge the short ones.
 */
public abstract class EventDispatcher {

    private static final String SUPER = Type.getInternalName(EventDispatcher.class);
    private static final String NAME = SUPER + "$Generated";
    private static final String EVENT = Type.getInternalName(Event.class);
    private static final String SEND = Type.getMethodDescriptor(Type.VOID_TYPE, Type.getType(Event.class));
    private static final String CONSTRUCTOR = Type
        .getMethodDescriptor(Type.VOID_TYPE, Type.getType(IEventListener[].class));
    private static final Type LISTENER = Type.getType(IEventListener.class);
    private static final Type HANDLER = Type.getType(Consumer.class);
    /** What is inside Forge's usual listener: the method of the mod and its annotation. */
    private static final Field HANDLER_FIELD = ReflectionHelper.findField(ASMEventHandler.class, "handler");
    private static final Field INFO_FIELD = ReflectionHelper.findField(ASMEventHandler.class, "subInfo");
    /** Java doesn't optimize methods that are too long. */
    private static final int LISTENERS_PER_METHOD = 32;

    /** What the constants of the next generated class are. */
    private static Object[] targets;

    /** The list this was made for. Forge makes a new one when a listener comes or goes. */
    public final IEventListener[] listeners;

    protected EventDispatcher(IEventListener[] listeners) {
        this.listeners = listeners;
    }

    protected abstract void send(Event event);

    /** Does the same as the loop in {@link EventBus#post}. */
    public final void post(Event event, EventBus bus, IEventExceptionHandler exceptionHandler) {
        try {
            send(event);
        } catch (Failure failure) {
            Throwable cause = failure.getCause();
            exceptionHandler.handleException(bus, event, listeners, failure.index, cause);
            Throwables.throwIfUnchecked(cause);
            throw new RuntimeException(cause);
        }
    }

    public static synchronized EventDispatcher create(IEventListener[] listeners) throws ReflectiveOperationException {
        try {
            targets = new Object[listeners.length];
            byte[] code = generate(listeners);
            MethodHandles.Lookup lookup = define(code);
            return (EventDispatcher) lookup
                .findConstructor(lookup.lookupClass(), MethodType.methodType(void.class, IEventListener[].class))
                .invoke(listeners);
        } catch (Throwable e) {
            throw new ReflectiveOperationException(e);
        } finally {
            targets = null;
        }
    }

    /**
     * A class without a name, which goes away together with its dispatcher. This has to be called through reflection,
     * because the build replaces direct calls with something that works on Java 8.
     */
    private static MethodHandles.Lookup define(byte[] code) throws ReflectiveOperationException {
        Class<?> option = Class.forName("java.lang.invoke.MethodHandles$Lookup$ClassOption");
        Object noOptions = Array.newInstance(option, 0);
        return (MethodHandles.Lookup) MethodHandles.Lookup.class
            .getMethod("defineHiddenClass", byte[].class, boolean.class, noOptions.getClass())
            .invoke(MethodHandles.lookup(), code, true, noOptions);
    }

    /** Called by the generated classes. */
    protected static Object[] takeTargets() {
        return targets;
    }

    /** Called by the generated classes. */
    protected static RuntimeException fail(Throwable cause, int index) {
        return new Failure(cause, index);
    }

    private static byte[] generate(IEventListener[] listeners) throws IllegalAccessException {
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        writer.visit(Opcodes.V1_6, Opcodes.ACC_FINAL | Opcodes.ACC_SUPER, NAME, null, SUPER, null);

        MethodVisitor constructor = writer.visitMethod(0, "<init>", CONSTRUCTOR, null, null);
        constructor.visitCode();
        constructor.visitVarInsn(Opcodes.ALOAD, 0);
        constructor.visitVarInsn(Opcodes.ALOAD, 1);
        constructor.visitMethodInsn(Opcodes.INVOKESPECIAL, SUPER, "<init>", CONSTRUCTOR, false);
        end(constructor);

        MethodVisitor constants = writer.visitMethod(Opcodes.ACC_STATIC, "<clinit>", "()V", null, null);
        constants.visitCode();
        constants.visitMethodInsn(Opcodes.INVOKESTATIC, SUPER, "takeTargets", "()[Ljava/lang/Object;", false);
        constants.visitVarInsn(Opcodes.ASTORE, 0);

        MethodVisitor send = writer.visitMethod(Opcodes.ACC_PROTECTED, "send", SEND, null, null);
        send.visitCode();
        for (int from = 0; from < listeners.length; from += LISTENERS_PER_METHOD) {
            String part = "send" + from;
            send.visitVarInsn(Opcodes.ALOAD, 1);
            send.visitMethodInsn(Opcodes.INVOKESTATIC, NAME, part, SEND, false);
            int to = Math.min(from + LISTENERS_PER_METHOD, listeners.length);
            generatePart(writer, constants, part, listeners, from, to);
        }
        end(send);
        end(constants);
        writer.visitEnd();
        return writer.toByteArray();
    }

    private static void generatePart(ClassWriter writer, MethodVisitor constants, String name, IEventListener[] listeners,
        int from, int to) throws IllegalAccessException {
        MethodVisitor method = writer.visitMethod(Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC, name, SEND, null, null);
        method.visitCode();
        // Variables: 0 is the event, 1 is whether it can be canceled, 2 is the index of the listener.
        method.visitVarInsn(Opcodes.ALOAD, 0);
        method.visitMethodInsn(Opcodes.INVOKEVIRTUAL, EVENT, "isCancelable", "()Z", false);
        method.visitVarInsn(Opcodes.ISTORE, 1);
        method.visitLdcInsn(from);
        method.visitVarInsn(Opcodes.ISTORE, 2);
        Label start = new Label();
        Label end = new Label();
        Label failed = new Label();
        method.visitTryCatchBlock(start, end, failed, "java/lang/Throwable");
        method.visitLabel(start);
        for (int i = from; i < to; i++) {
            method.visitLdcInsn(i);
            method.visitVarInsn(Opcodes.ISTORE, 2);
            IEventListener listener = listeners[i];
            // Forge's usual listener only checks whether the event is canceled before it calls the method of the mod.
            boolean usual = listener.getClass() == ASMEventHandler.class;
            Object target = usual ? HANDLER_FIELD.get(listener) : listener;
            Type type = usual ? HANDLER : LISTENER;
            targets[i] = target;

            String field = "listener" + i;
            writer.visitField(
                Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC | Opcodes.ACC_FINAL,
                field,
                type.getDescriptor(),
                null,
                null).visitEnd();
            constants.visitVarInsn(Opcodes.ALOAD, 0);
            constants.visitLdcInsn(i);
            constants.visitInsn(Opcodes.AALOAD);
            constants.visitTypeInsn(Opcodes.CHECKCAST, type.getInternalName());
            constants.visitFieldInsn(Opcodes.PUTSTATIC, NAME, field, type.getDescriptor());

            Label next = new Label();
            if (usual && !((SubscribeEvent) INFO_FIELD.get(listener)).receiveCanceled()) {
                Label call = new Label();
                method.visitVarInsn(Opcodes.ILOAD, 1);
                method.visitJumpInsn(Opcodes.IFEQ, call);
                method.visitVarInsn(Opcodes.ALOAD, 0);
                method.visitMethodInsn(Opcodes.INVOKEVIRTUAL, EVENT, "isCanceled", "()Z", false);
                method.visitJumpInsn(Opcodes.IFNE, next);
                method.visitLabel(call);
            }
            method.visitFieldInsn(Opcodes.GETSTATIC, NAME, field, type.getDescriptor());
            method.visitVarInsn(Opcodes.ALOAD, 0);
            method.visitMethodInsn(
                Opcodes.INVOKEINTERFACE,
                type.getInternalName(),
                usual ? "accept" : "invoke",
                usual ? "(Ljava/lang/Object;)V" : SEND,
                true);
            method.visitLabel(next);
        }
        method.visitLabel(end);
        method.visitInsn(Opcodes.RETURN);
        method.visitLabel(failed);
        method.visitVarInsn(Opcodes.ILOAD, 2);
        method.visitMethodInsn(
            Opcodes.INVOKESTATIC,
            SUPER,
            "fail",
            "(Ljava/lang/Throwable;I)Ljava/lang/RuntimeException;",
            false);
        method.visitInsn(Opcodes.ATHROW);
        method.visitMaxs(0, 0);
        method.visitEnd();
    }

    private static void end(MethodVisitor method) {
        method.visitInsn(Opcodes.RETURN);
        method.visitMaxs(0, 0);
        method.visitEnd();
    }

    private static final class Failure extends RuntimeException {

        private final int index;

        private Failure(Throwable cause, int index) {
            super(null, cause, false, false);
            this.index = index;
        }

    }

}
