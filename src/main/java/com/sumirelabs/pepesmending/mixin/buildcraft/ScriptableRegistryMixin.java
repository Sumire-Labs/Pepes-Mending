package com.sumirelabs.pepesmending.mixin.buildcraft;

import java.io.Closeable;
import java.nio.file.FileSystem;
import java.nio.file.Path;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sumirelabs.pepesmending.forge.ModFiles;

import buildcraft.lib.script.ScriptableRegistry;

/** Stops BuildCraft from opening every mod file again for each of its registries at startup. */
@Mixin(value = ScriptableRegistry.class, remap = false)
public abstract class ScriptableRegistryMixin {

    @WrapOperation(
        method = "getRoot",
        at = @At(
            value = "INVOKE",
            target = "Ljava/nio/file/FileSystems;newFileSystem(Ljava/nio/file/Path;Ljava/lang/ClassLoader;)Ljava/nio/file/FileSystem;"))
    private FileSystem pepesmending$shareFile(Path file, ClassLoader loader, Operation<FileSystem> original) {
        return ModFiles.open(file, () -> original.call(file, loader));
    }

    @WrapWithCondition(
        method = "loadScripts0",
        at = @At(value = "INVOKE", target = "Lorg/apache/commons/io/IOUtils;closeQuietly(Ljava/io/Closeable;)V"))
    private boolean pepesmending$keepOpen(Closeable file) {
        return !ModFiles.isShared(file);
    }

}
