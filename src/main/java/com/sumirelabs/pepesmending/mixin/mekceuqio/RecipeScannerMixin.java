package com.sumirelabs.pepesmending.mixin.mekceuqio;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import mekanism.qioprocessing.common.recipe.RecipeItemKey;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/**
 * Builds the key of each item once instead of once per ingredient at startup.
 * <p>
 * The scan of the crafting recipes shares equal keys, but it built a new one first, with NBT copies and a SHA-256 hash.
 * About nine of ten were thrown away. This compares the same three things as the key, only before it is built.
 */
@Mixin(targets = "mekanism.qioprocessing.common.recipe.RecipeScanner$Capture", remap = false)
public abstract class RecipeScannerMixin {

    @Unique
    private final Map<List<Object>, RecipeItemKey> pepesmending$keys = new HashMap<>();

    @WrapMethod(method = "item")
    private RecipeItemKey pepesmending$findKey(ItemStack stack, Operation<RecipeItemKey> original) {
        int metadata = stack.getMetadata();
        NBTTagCompound nbt = stack.serializeNBT();
        nbt.setByte("Count", (byte) 1);
        RecipeItemKey key = pepesmending$keys.get(Arrays.asList(stack.getItem(), metadata, nbt));
        if (key == null) {
            key = original.call(stack);
            // The tag still belongs to the item, which may change.
            pepesmending$keys.put(Arrays.asList(stack.getItem(), metadata, nbt.copy()), key);
        }
        return key;
    }

}
