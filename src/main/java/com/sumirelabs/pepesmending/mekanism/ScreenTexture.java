package com.sumirelabs.pepesmending.mekanism;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;

import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.MemoryCacheImageInputStream;

import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;

import com.sumirelabs.pepesmending.Reference;

import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

/**
 * The part of the Large Solar Neutron Activator's screen texture that its model shows: the left eighth of the lowest
 * 64th. It is decoded on another thread and uploaded when it is drawn for the first time.
 */
public final class ScreenTexture extends AbstractTexture {

    private static final int COLUMNS = 8;
    private static final int ROWS = 64;

    private final ResourceLocation location;
    private CompletableFuture<BufferedImage> image;

    public ScreenTexture(ResourceLocation location) {
        this.location = location;
    }

    @Override
    public void loadTexture(IResourceManager resourceManager) throws IOException {
        deleteGlTexture();
        try (IResource resource = resourceManager.getResource(location)) {
            byte[] file = IOUtils.toByteArray(resource.getInputStream());
            image = CompletableFuture.supplyAsync(() -> decode(file));
        }
    }

    @Override
    public int getGlTextureId() {
        if (image != null) {
            BufferedImage decoded = image.join();
            image = null;
            TextureUtil.uploadTextureImageAllocate(super.getGlTextureId(), decoded, false, false);
        }
        return super.getGlTextureId();
    }

    private BufferedImage decode(byte[] file) {
        ImageReader reader = ImageIO.getImageReadersByFormatName("png").next();
        try (ImageInputStream input = new MemoryCacheImageInputStream(new ByteArrayInputStream(file))) {
            reader.setInput(input, true, true);
            int width = Math.max(1, reader.getWidth(0) / COLUMNS);
            int height = Math.max(1, reader.getHeight(0) / ROWS);
            ImageReadParam used = reader.getDefaultReadParam();
            used.setSourceRegion(new Rectangle(0, reader.getHeight(0) - height, width, height));
            return reader.read(0, used);
        } catch (IOException e) {
            LogManager.getLogger(Reference.MOD_NAME).warn("Failed to load texture: {}", location, e);
            return new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        } finally {
            reader.dispose();
        }
    }

}
