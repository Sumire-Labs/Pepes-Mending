package com.sumirelabs.pepesmending.forge;

import java.lang.ref.SoftReference;
import java.util.Map;
import java.util.function.Supplier;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.RegistryManager;

/**
 * Keeps the names and numbers of all blocks, items and so on in the form in which Forge writes them into the world.
 * <p>
 * They can't change while the registries are locked, which they are in every running world.
 */
public final class SavedRegistries {

    /** About 10 MB in a large pack, so Java may drop it when memory gets tight. */
    private static volatile SoftReference<Map<ResourceLocation, ForgeRegistry.Snapshot>> kept = new SoftReference<>(null);

    private SavedRegistries() {}

    public static Map<ResourceLocation, ForgeRegistry.Snapshot> get(RegistryManager manager,
        Supplier<Map<ResourceLocation, ForgeRegistry.Snapshot>> takeSnapshot) {
        Map<ResourceLocation, ForgeRegistry.Snapshot> snapshots = kept.get();
        if (snapshots != null) return snapshots;
        snapshots = takeSnapshot.get();
        for (ResourceLocation name : snapshots.keySet()) {
            if (!manager.getRegistry(name).isLocked()) return snapshots;
        }
        snapshots.replaceAll((name, snapshot) -> new Written(snapshot.write()));
        kept = new SoftReference<>(snapshots);
        return snapshots;
    }

    public static void forget() {
        kept = new SoftReference<>(null);
    }

    private static final class Written extends ForgeRegistry.Snapshot {

        private final NBTTagCompound data;

        private Written(NBTTagCompound data) {
            this.data = data;
        }

        @Override
        public NBTTagCompound write() {
            return data;
        }

    }

}
