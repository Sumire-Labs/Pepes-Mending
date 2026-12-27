package com.sumirelabs.pepesmending.mixin.minecraft;

import java.nio.FloatBuffer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.renderer.ActiveRenderInfo;

@Mixin(ActiveRenderInfo.class)
public interface ActiveRenderInfoAccessor {

    /** The view matrix that the world is being drawn with. */
    @Accessor("MODELVIEW")
    static FloatBuffer pepesmending$getModelview() {
        throw new AssertionError();
    }

    /** The projection matrix that the world is being drawn with. */
    @Accessor("PROJECTION")
    static FloatBuffer pepesmending$getProjection() {
        throw new AssertionError();
    }

}
