package com.sumirelabs.pepesmending.mixin.journeymap;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import journeymap.api.v2.client.ui.component.LayeredScreen;

/** Lets {@link MinecraftMixin} tell a popup that it is already being closed. */
@Mixin(value = LayeredScreen.class, remap = false)
public interface LayeredScreenAccessor {

    @Accessor("closing")
    void pepesmending$setClosing(boolean closing);

}
