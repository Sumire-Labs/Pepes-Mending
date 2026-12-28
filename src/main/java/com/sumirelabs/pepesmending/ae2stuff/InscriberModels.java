package com.sumirelabs.pepesmending.ae2stuff;

import java.util.Collection;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.model.ModelRotation;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.ICustomModelLoader;
import net.minecraftforge.client.model.IModel;
import net.minecraftforge.client.model.ModelLoaderRegistry;
import net.minecraftforge.client.model.ModelStateComposition;
import net.minecraftforge.common.model.IModelState;

/**
 * Turns the model of the Advanced Inscriber. The files of AE2 Stuff and of resource packs know no direction for it, so
 * this takes the model they have and rotates it. Its front is in the north.
 */
public class InscriberModels implements ICustomModelLoader {

    private static final Pattern FACING = Pattern.compile(",facing=(\\w+)");

    @Override
    public boolean accepts(ResourceLocation location) {
        return location instanceof ModelResourceLocation model && model.getNamespace().equals("ae2stuff")
            && model.getPath().equals("inscriber")
            && FACING.matcher(model.getVariant()).find();
    }

    @Override
    public IModel loadModel(ResourceLocation location) throws Exception {
        String variant = ((ModelResourceLocation) location).getVariant();
        Matcher facing = FACING.matcher(variant);
        facing.find();
        // South is 0 here, but models are turned starting from the north.
        int angle = (int) EnumFacing.byName(facing.group(1)).getHorizontalAngle() + 180;
        ResourceLocation file = new ResourceLocation(location.getNamespace(), location.getPath());
        IModel model = ModelLoaderRegistry.getModel(new ModelResourceLocation(file, facing.replaceFirst("")));
        return new TurnedModel(model, ModelRotation.getModelRotation(0, angle));
    }

    @Override
    public void onResourceManagerReload(IResourceManager resources) {}

    private record TurnedModel(IModel model, ModelRotation rotation) implements IModel {

        @Override
        public IModelState getDefaultState() {
            return new ModelStateComposition(rotation, model.getDefaultState());
        }

        @Override
        public IBakedModel bake(IModelState state, VertexFormat format,
            Function<ResourceLocation, TextureAtlasSprite> textures) {
            return model.bake(state, format, textures);
        }

        @Override
        public Collection<ResourceLocation> getDependencies() {
            return model.getDependencies();
        }

        @Override
        public Collection<ResourceLocation> getTextures() {
            return model.getTextures();
        }

    }

}
