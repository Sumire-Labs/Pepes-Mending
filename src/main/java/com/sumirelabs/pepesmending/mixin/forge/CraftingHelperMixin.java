package com.sumirelabs.pepesmending.mixin.forge;

import java.io.Closeable;
import java.nio.file.FileSystem;
import java.nio.file.Path;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sumirelabs.pepesmending.forge.ModFiles;

import net.minecraftforge.common.crafting.CraftingHelper;

/** Stops Forge from opening every mod file again for each search at startup. Many mods search through this class too. */
@Mixin(value = CraftingHelper.class, remap = false)
public abstract class CraftingHelperMixin {

    @WrapOperation(
        method = {
            "findFiles(Lnet/minecraftforge/fml/common/ModContainer;Ljava/lang/String;Ljava/util/function/Function;Ljava/util/function/BiFunction;ZZ)Z",
            "loadFactories(Lnet/minecraftforge/fml/common/ModContainer;Ljava/lang/String;[Lnet/minecraftforge/common/crafting/CraftingHelper$FactoryLoader;)V" },
        at = @At(
            value = "INVOKE",
            target = "Ljava/nio/file/FileSystems;newFileSystem(Ljava/nio/file/Path;Ljava/lang/ClassLoader;)Ljava/nio/file/FileSystem;"),
        require = 2)
    private static FileSystem pepesmending$shareFile(Path file, ClassLoader loader, Operation<FileSystem> original) {
        return ModFiles.open(file, () -> original.call(file, loader));
    }

    @WrapWithCondition(
        method = {
            "findFiles(Lnet/minecraftforge/fml/common/ModContainer;Ljava/lang/String;Ljava/util/function/Function;Ljava/util/function/BiFunction;ZZ)Z",
            "loadFactories(Lnet/minecraftforge/fml/common/ModContainer;Ljava/lang/String;[Lnet/minecraftforge/common/crafting/CraftingHelper$FactoryLoader;)V" },
        at = @At(value = "INVOKE", target = "Lorg/apache/commons/io/IOUtils;closeQuietly(Ljava/io/Closeable;)V"),
        require = 2)
    private static boolean pepesmending$keepOpen(Closeable file) {
        return !ModFiles.isShared(file);
    }

}
