package com.sumirelabs.pepesmending.cleanroom;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

/**
 * Finds classes by asking only the jars and folders that contain their package.
 * <p>
 * Java asks every jar and folder in turn, several times for each class, which adds up with hundreds of mods. This
 * replaces the class path inside a class loader by a subclass that knows the packages of each jar and folder. Everything
 * else, including the search in the ones that are left, is still done by Java's own class path, so the result is the
 * same. Only packages that are added to a folder while the game runs may stay unnoticed.
 */
public final class ClassPathLookup {

    private static final String SUBCLASS = "com.sumirelabs.pepesmending.cleanroom.IndexedClassPath";
    private static final String VERSIONS = "META-INF/versions/";

    private final Object classPath;
    private final Method findInClassPath;
    private final Method getFromClassPath;
    /** One for each jar or folder, in order. Java appends to it as it opens them. */
    private final List<?> loaders;
    private final Method findInLoader;
    private final Method getFromLoader;

    private final Map<String, Object[]> loadersByPackage = new ConcurrentHashMap<>();
    /** The loaders that aren't jars, like folders. Their packages aren't known in advance. */
    private Object[] otherLoaders = {};
    private int indexedLoaders;
    /** Without the folders that don't have the package. Starts anew when the class path grows. */
    private volatile Map<String, Object[]> candidatesByPackage = new ConcurrentHashMap<>();
    /** What the disk answered, by folder and package. */
    private final Map<List<Object>, Boolean> packagesInFolders = new ConcurrentHashMap<>();

    private final AtomicInteger changes = new AtomicInteger();
    private volatile int indexedChanges = -1;
    private final Runnable afterChange;
    /** Java searches on its own again. */
    private volatile boolean off;

    private ClassPathLookup(Object classPath, Runnable afterChange) throws ReflectiveOperationException {
        Class<?> type = classPath.getClass();
        this.classPath = classPath;
        this.afterChange = afterChange;
        findInClassPath = type.getMethod("findResource", String.class);
        findInClassPath.setAccessible(true);
        getFromClassPath = type.getMethod("getResource", String.class);
        getFromClassPath.setAccessible(true);
        loaders = (List<?>) read(type, "loaders", classPath);
        Class<?> loader = Class.forName(type.getName() + "$Loader");
        findInLoader = loader.getDeclaredMethod("findResource", String.class);
        findInLoader.setAccessible(true);
        getFromLoader = loader.getDeclaredMethod("getResource", String.class);
        getFromLoader.setAccessible(true);
    }

    /** Also covers Java's own class loader, which Cleanroom asks for each mod class first. */
    static void install(URLClassLoader loader, Runnable afterChange) throws ReflectiveOperationException {
        Field field = URLClassLoader.class.getDeclaredField("ucp");
        field.setAccessible(true);
        Field parentField = Class.forName("jdk.internal.loader.BuiltinClassLoader").getDeclaredField("ucp");
        parentField.setAccessible(true);

        Class<?> subclass = (Class<?>) loader.getClass().getMethod("defineClass", String.class, byte[].class)
            .invoke(loader, SUBCLASS, subclass(field.get(loader).getClass()));
        install(field, loader, subclass, afterChange);
        install(parentField, loader.getParent(), subclass, () -> {});
    }

    private static void install(Field field, ClassLoader loader, Class<?> subclass, Runnable afterChange)
        throws ReflectiveOperationException {
        Object classPath = field.get(loader);
        ClassPathLookup lookup = new ClassPathLookup(classPath, afterChange);

        // Also loads all classes the lookup needs, because it can't find classes for itself.
        lookup.compare("com/sumirelabs/pepesmending/cleanroom/ClassPathLookup.class");
        lookup.compare("net/minecraftforge/fml/common/Mod.class");
        lookup.compare("com/sumirelabs/pepesmending/missing/Missing.class");
        lookup.compare("mcmod.info");

        field.set(loader, subclass.getConstructor(classPath.getClass(), ClassPathLookup.class)
            .newInstance(classPath, lookup));
        lookup.changed();
    }

    /** Called by the subclass. */
    public URL findResource(String name) {
        return (URL) search(name, findInClassPath, findInLoader);
    }

    /** Called by the subclass. The result has a type that is internal to Java. */
    public Object getResource(String name) {
        return search(name, getFromClassPath, getFromLoader);
    }

    private Object search(String name, Method inClassPath, Method inLoader) {
        if (off || !name.endsWith(".class")) return call(inClassPath, classPath, name);
        if (indexedChanges != changes.get()) index();
        if (off) return call(inClassPath, classPath, name);
        for (Object loader : candidates(packageOf(name))) {
            Object found = call(inLoader, loader, name);
            if (found != null) return found;
        }
        return null;
    }

    private Object[] candidates(String name) {
        Map<String, Object[]> known = candidatesByPackage;
        Object[] candidates = known.get(name);
        if (candidates != null) return candidates;
        Object[] all = loadersByPackage.get(name);
        candidates = Arrays.stream(all == null ? otherLoaders : all)
            .filter(loader -> !loader.getClass().getName().endsWith("$FileLoader") || hasPackage(loader, name))
            .toArray();
        known.put(name, candidates);
        return candidates;
    }

    /** Asking the disk is slow on Windows, so this doesn't look for packages inside of missing ones. */
    private boolean hasPackage(Object folder, String name) {
        if (!name.isEmpty() && !hasPackage(folder, packageOf(name.substring(0, name.length() - 1)))) return false;
        return packagesInFolders
            .computeIfAbsent(Arrays.asList(folder, name), key -> call(findInLoader, folder, name) != null);
    }

    /** Called by the subclass after something was added to the class path. */
    public void changed() {
        changes.incrementAndGet();
        afterChange.run();
    }

    /** Called by the subclass once the class path is closed. */
    public void closed() {
        off = true;
    }

    private synchronized void index() {
        int current = changes.get();
        if (off || indexedChanges == current) return;
        try {
            // Java opens jars only once it needs them. Looking for something that doesn't exist opens all of them.
            call(findInClassPath, classPath, "com/sumirelabs/pepesmending/missing/Missing.class");
            Object[] all;
            synchronized (classPath) {
                all = loaders.toArray();
            }
            for (; indexedLoaders < all.length; indexedLoaders++) add(all[indexedLoaders]);
            candidatesByPackage = new ConcurrentHashMap<>();
            indexedChanges = current;
        } catch (ReflectiveOperationException | RuntimeException e) {
            off = true;
        }
    }

    private void add(Object loader) throws ReflectiveOperationException {
        if (!loader.getClass().getName().endsWith("$JarLoader")) {
            for (Map.Entry<String, Object[]> entry : loadersByPackage.entrySet()) {
                entry.setValue(append(entry.getValue(), loader));
            }
            otherLoaders = append(otherLoaders, loader);
            return;
        }
        boolean signed = false;
        Set<String> packages = new HashSet<>();
        Enumeration<JarEntry> entries = ((JarFile) read(loader.getClass(), "jar", loader)).entries();
        while (entries.hasMoreElements()) {
            String name = entries.nextElement().getName();
            signed |= name.startsWith("META-INF/") && name.endsWith(".SF");
            if (!name.endsWith(".class")) continue;
            packages.add(packageOf(name));
            if (name.startsWith(VERSIONS)) packages.add(packageOf(name.substring(name.indexOf('/', VERSIONS.length()) + 1)));
        }
        if (signed) SignedJars.dropDigests((URL) read(loader.getClass().getSuperclass(), "base", loader));
        for (String name : packages) {
            Object[] before = loadersByPackage.get(name);
            loadersByPackage.put(name, append(before == null ? otherLoaders : before, loader));
        }
    }

    private void compare(String name) {
        Object expected = call(findInClassPath, classPath, name);
        Object found = findResource(name);
        if (off || !Objects.equals(String.valueOf(expected), String.valueOf(found))
            || (getResource(name) == null) != (expected == null)) {
            throw new IllegalStateException("Found " + found + " instead of " + expected);
        }
    }

    static String packageOf(String file) {
        return file.substring(0, file.lastIndexOf('/') + 1);
    }

    private static Object[] append(Object[] array, Object element) {
        Object[] longer = Arrays.copyOf(array, array.length + 1);
        longer[array.length] = element;
        return longer;
    }

    private static Object read(Class<?> type, String name, Object object) throws ReflectiveOperationException {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(object);
    }

    private static Object call(Method method, Object object, String name) {
        try {
            return method.invoke(object, name);
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof RuntimeException) throw (RuntimeException) e.getCause();
            if (e.getCause() instanceof Error) throw (Error) e.getCause();
            throw new IllegalStateException(e.getCause());
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Java's class path is an internal class that doesn't exist when compiling for Java 8, so its subclass is written
     * here. It passes every call on to the original, except that {@code findResource} and {@code getResource} go to this
     * class.
     */
    private static byte[] subclass(Class<?> classPath) {
        String self = SUBCLASS.replace('.', '/');
        String parent = Type.getInternalName(classPath);
        String parentType = Type.getDescriptor(classPath);
        String lookup = Type.getInternalName(ClassPathLookup.class);
        String lookupType = Type.getDescriptor(ClassPathLookup.class);

        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        writer.visit(Opcodes.V1_8, Opcodes.ACC_PUBLIC | Opcodes.ACC_SUPER, self, null, parent, null);
        writer.visitField(Opcodes.ACC_PRIVATE | Opcodes.ACC_FINAL, "original", parentType, null, null).visitEnd();
        writer.visitField(Opcodes.ACC_PRIVATE | Opcodes.ACC_FINAL, "lookup", lookupType, null, null).visitEnd();

        MethodVisitor code = writer
            .visitMethod(Opcodes.ACC_PUBLIC, "<init>", "(" + parentType + lookupType + ")V", null, null);
        code.visitCode();
        code.visitVarInsn(Opcodes.ALOAD, 0);
        code.visitInsn(Opcodes.ICONST_0);
        code.visitTypeInsn(Opcodes.ANEWARRAY, "java/net/URL");
        code.visitMethodInsn(Opcodes.INVOKESPECIAL, parent, "<init>", "([Ljava/net/URL;)V", false);
        code.visitVarInsn(Opcodes.ALOAD, 0);
        code.visitVarInsn(Opcodes.ALOAD, 1);
        code.visitFieldInsn(Opcodes.PUTFIELD, self, "original", parentType);
        code.visitVarInsn(Opcodes.ALOAD, 0);
        code.visitVarInsn(Opcodes.ALOAD, 2);
        code.visitFieldInsn(Opcodes.PUTFIELD, self, "lookup", lookupType);
        code.visitInsn(Opcodes.RETURN);
        code.visitMaxs(0, 0);
        code.visitEnd();

        for (Method method : classPath.getDeclaredMethods()) {
            if (!Modifier.isPublic(method.getModifiers()) || Modifier.isStatic(method.getModifiers())) continue;
            String name = method.getName();
            String type = Type.getMethodDescriptor(method);
            boolean get = name.equals("getResource") && method.getParameterCount() == 1;
            boolean find = get || name.equals("findResource") && method.getParameterCount() == 1;
            code = writer.visitMethod(Opcodes.ACC_PUBLIC, name, type, null, null);
            code.visitCode();
            code.visitVarInsn(Opcodes.ALOAD, 0);
            code.visitFieldInsn(Opcodes.GETFIELD, self, find ? "lookup" : "original", find ? lookupType : parentType);
            int index = 1;
            for (Type argument : Type.getArgumentTypes(method)) {
                code.visitVarInsn(argument.getOpcode(Opcodes.ILOAD), index);
                index += argument.getSize();
            }
            String called = get ? "(Ljava/lang/String;)Ljava/lang/Object;" : type;
            code.visitMethodInsn(Opcodes.INVOKEVIRTUAL, find ? lookup : parent, name, called, false);
            if (get) code.visitTypeInsn(Opcodes.CHECKCAST, Type.getInternalName(method.getReturnType()));
            boolean add = name.startsWith("add");
            if (add || name.startsWith("close")) {
                code.visitVarInsn(Opcodes.ALOAD, 0);
                code.visitFieldInsn(Opcodes.GETFIELD, self, "lookup", lookupType);
                code.visitMethodInsn(Opcodes.INVOKEVIRTUAL, lookup, add ? "changed" : "closed", "()V", false);
            }
            code.visitInsn(Type.getReturnType(method).getOpcode(Opcodes.IRETURN));
            code.visitMaxs(0, 0);
            code.visitEnd();
        }
        writer.visitEnd();
        return writer.toByteArray();
    }

}
