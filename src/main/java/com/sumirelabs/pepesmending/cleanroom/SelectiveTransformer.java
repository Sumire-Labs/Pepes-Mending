package com.sumirelabs.pepesmending.cleanroom;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.zip.CRC32;

import net.minecraft.launchwrapper.IClassTransformer;
import net.minecraft.launchwrapper.Launch;

/**
 * Gives a coremod only the mod classes it is looking for.
 * <p>
 * Some coremods read every class of the game to find the few that use a certain name. One of them also writes every
 * class anew, which makes renaming read it once more. The names a class uses are listed at its start, so a look at that
 * list is enough to tell that the coremod would leave the class as it is.
 */
public final class SelectiveTransformer implements IClassTransformer {

    private static final String FLUIDLOGGED = "git.jbredwards.fluidlogged_api.";
    private static final String FLUIDLOGGED_TRANSFORMERS = FLUIDLOGGED + "mod.asm.transformers.";

    private final IClassTransformer original;
    private final int priority;
    /** The coremod treats classes that start with one of these differently. */
    private final String[] ownClasses;
    private final byte[][] names;

    private SelectiveTransformer(IClassTransformer original, String[] ownClasses, String... names)
        throws ReflectiveOperationException {
        this.original = original;
        this.priority = (int) IClassTransformer.class.getMethod("getPriority").invoke(original);
        this.ownClasses = ownClasses;
        this.names = new byte[names.length][];
        for (int i = 0; i < names.length; i++) this.names[i] = names[i].getBytes(StandardCharsets.US_ASCII);
    }

    static void install() throws ReflectiveOperationException, IOException {
        for (IClassTransformer transformer : Launch.classLoader.getTransformers()) {
            Class<?> wrapper = transformer.getClass().getSuperclass();
            if (!wrapper.getName().equals("net.minecraftforge.fml.common.asm.ASMTransformerWrapper$TransformerWrapper")) continue;
            Field field = wrapper.getDeclaredField("parent");
            field.setAccessible(true);
            IClassTransformer selective = select((IClassTransformer) field.get(transformer));
            if (selective != null) field.set(transformer, selective);
        }
    }

    /** Other versions of these coremods may do more, so each one is only for the version that was checked. */
    private static IClassTransformer select(IClassTransformer original) throws ReflectiveOperationException, IOException {
        String name = original.getClass().getName();
        switch (name) {
            case "micdoodle8.mods.miccore.MicdoodleTransformer":
                if (!isVersion(name, 0x843b1960L)) return null;
                return new SelectiveTransformer(
                    original,
                    new String[] { "micdoodle8", "appeng.worldgen.MeteoritePlacer", "ic2.core.block.TileEntityBlock",
                        "sync.common.tileentity.TileEntityDualVertical" },
                    (String) original.getClass().getMethod("getName", String.class).invoke(original, "intCache"),
                    (String) original.getClass().getMethod("getObfName", String.class).invoke(original, "intCache"));
            case FLUIDLOGGED_TRANSFORMERS + "TransformerMethodRedirects":
                if (!isVersion(name, 0xe6395beeL)) return null;
                return new SelectiveTransformer(
                    original,
                    new String[] { FLUIDLOGGED },
                    "canConnectRedstone",
                    "getExplosionResistance",
                    "containsAnyLiquid",
                    "func_72953_d",
                    "isMaterialInBB",
                    "func_72875_a");
            case FLUIDLOGGED_TRANSFORMERS + "TransformerLevelProperty":
                if (!isVersion(name, 0xb728179aL)) return null;
                return new SelectiveTransformer(
                    original,
                    new String[] { FLUIDLOGGED },
                    "net/minecraft/block/BlockLiquid",
                    "net/minecraftforge/fluids/BlockFluidBase");
            case FLUIDLOGGED_TRANSFORMERS + "TransformerModdedBoats":
                if (!isVersion(name, 0xecf4bb66L)) return null;
                return new SelectiveTransformer(
                    original,
                    new String[] { FLUIDLOGGED },
                    "net/minecraft/entity/item/EntityBoat");
            case "li.cil.oc.common.asm.ClassTransformer":
                if (!isVersion(name, 0x52643023L)) return null;
                return new SelectiveTransformer(
                    original,
                    new String[] { "li.cil.oc." },
                    "li/cil/oc/api/network/SimpleComponent");
            default:
                return null;
        }
    }

    private static boolean isVersion(String name, long expected) throws IOException {
        CRC32 checksum = new CRC32();
        checksum.update(Launch.classLoader.getClassBytes(name));
        return checksum.getValue() == expected;
    }

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (bytes != null && name.equals(transformedName) && ModClassRemap.isModClass(name) && !isOwnClass(name)
            && !usesAny(bytes, names)) {
            return bytes;
        }
        return original.transform(name, transformedName, bytes);
    }

    /** Cleanroom sorts by this. Forge doesn't have it. */
    public int getPriority() {
        return priority;
    }

    /** Shown when the coremod fails. */
    @Override
    public String toString() {
        return original.toString();
    }

    private boolean isOwnClass(String name) {
        for (String own : ownClasses) {
            if (name.startsWith(own)) return true;
        }
        return false;
    }

    /** Whether the constant pool of the class contains one of the names. Also true if it can't be read. */
    static boolean usesAny(byte[] bytes, byte[]... names) {
        try {
            int count = unsignedShort(bytes, 8);
            int position = 10;
            for (int i = 1; i < count; i++) {
                switch (bytes[position]) {
                    case 1: // text
                        int length = unsignedShort(bytes, position + 1);
                        for (byte[] name : names) {
                            if (name.length == length && startsWith(bytes, position + 3, name)) return true;
                        }
                        position += 3 + length;
                        break;
                    case 3: // int
                    case 4: // float
                    case 9: // field
                    case 10: // method
                    case 11: // method of an interface
                    case 12: // name and type
                    case 17: // dynamic constant
                    case 18: // dynamic call
                        position += 5;
                        break;
                    case 5: // long
                    case 6: // double
                        position += 9;
                        i++; // These two count twice.
                        break;
                    case 7: // class
                    case 8: // string
                    case 16: // method type
                    case 19: // module
                    case 20: // package
                        position += 3;
                        break;
                    case 15: // method handle
                        position += 4;
                        break;
                    default:
                        return true;
                }
            }
            return false;
        } catch (ArrayIndexOutOfBoundsException e) {
            return true;
        }
    }

    private static boolean startsWith(byte[] bytes, int position, byte[] name) {
        for (int i = 0; i < name.length; i++) {
            if (bytes[position + i] != name[i]) return false;
        }
        return true;
    }

    private static int unsignedShort(byte[] bytes, int position) {
        return (bytes[position] & 0xFF) << 8 | bytes[position + 1] & 0xFF;
    }

}
