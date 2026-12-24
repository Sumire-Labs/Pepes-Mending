package com.sumirelabs.pepesmending.mixin.minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sumirelabs.pepesmending.minecraft.AtlasUpload;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.Stitcher;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraftforge.fml.common.ProgressManager;

/**
 * Speeds up loading the texture atlas.
 * <p>
 * Minecraft uploads every mipmap level of every sprite on its own. With 50000 sprites, those 250000 uploads take
 * seconds. This collects the sprites and uploads them together, before mods are told that the atlas is ready.
 */
@Mixin(TextureMap.class)
public abstract class TextureMapMixin {

    @Shadow private int mipmapLevels;

    @Unique private AtlasUpload pepesmending$upload;

    @Inject(
        method = "finishLoading",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/texture/TextureUtil;allocateTextureImpl(IIII)V",
            remap = true),
        remap = false)
    private void pepesmending$start(Stitcher stitcher, ProgressManager.ProgressBar bar, int minSize, int maxSize,
        CallbackInfo ci) {
        pepesmending$upload = new AtlasUpload(stitcher.getCurrentWidth(), stitcher.getCurrentHeight(), mipmapLevels);
    }

    @WrapOperation(
        method = "finishLoading",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/texture/TextureUtil;uploadTextureMipmap([[IIIIIZZ)V",
            remap = true),
        remap = false)
    private void pepesmending$collect(int[][] pixels, int width, int height, int x, int y, boolean blur, boolean clamp,
        Operation<Void> original) {
        // Minecraft recolors the pixels for 3D anaglyph while uploading.
        boolean plain = !blur && !clamp && !Minecraft.getMinecraft().gameSettings.anaglyph;
        if (plain && pepesmending$upload.add(pixels, x, y, width, height)) return;
        pepesmending$upload.finish();
        original.call(pixels, width, height, x, y, blur, clamp);
    }

    @Inject(
        method = "finishLoading",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraftforge/client/ForgeHooksClient;onTextureStitchedPost(Lnet/minecraft/client/renderer/texture/TextureMap;)V"),
        remap = false)
    private void pepesmending$finish(CallbackInfo ci) {
        pepesmending$upload.finish();
        pepesmending$upload = null;
    }

}
