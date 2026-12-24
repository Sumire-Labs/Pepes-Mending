package com.sumirelabs.pepesmending.cleanroom;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModClassRemapTest {

    @Test
    void onlyModClassesAreSkipped() {
        assertTrue(ModClassRemap.isModClass("mekanism.common.Mekanism"));
        assertTrue(ModClassRemap.isModClass("mekanism/common/Mekanism"));

        assertFalse(ModClassRemap.isModClass("aip"));
        assertFalse(ModClassRemap.isModClass("net.minecraft.item.ItemStack"));
        assertFalse(ModClassRemap.isModClass("net/minecraft/item/ItemStack"));
        assertFalse(ModClassRemap.isModClass("net.minecraftforge.fml.common.Loader"));
        assertFalse(ModClassRemap.isModClass("com.cleanroommc.common.CleanroomVersion"));
    }

}
