package com.sumirelabs.pepesmending.mixin.codechickenlib;

import java.io.Closeable;
import java.nio.file.FileSystem;
import java.nio.file.Path;
import java.util.Arrays;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sumirelabs.pepesmending.forge.ModFiles;

import codechicken.lib.model.loader.blockstate.CCBlockStateLoader;

/** Stops CodeChickenLib from opening every mod file once more at startup. */
@Mixin(value = CCBlockStateLoader.class, remap = false)
public abstract class CCBlockStateLoaderMixin {

    @WrapOperation(
        method = "loadFactories",
        at = @At(
            value = "INVOKE",
            target = "Ljava/nio/file/FileSystems;newFileSystem(Ljava/nio/file/Path;Ljava/lang/ClassLoader;)Ljava/nio/file/FileSystem;"))
    private static FileSystem pepesmending$shareFile(Path file, ClassLoader loader, Operation<FileSystem> original) {
        return ModFiles.open(file, () -> original.call(file, loader));
    }

    @ModifyArg(
        method = "loadFactories",
        at = @At(value = "INVOKE", target = "Lorg/apache/commons/io/IOUtils;closeQuietly([Ljava/io/Closeable;)V"),
        require = 3)
    private static Closeable[] pepesmending$keepOpen(Closeable[] files) {
        return Arrays.stream(files).filter(file -> !ModFiles.isShared(file)).toArray(Closeable[]::new);
    }

}
