package com.sumirelabs.pepesmending.mixin.minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;

/** Lets {@link ServerWorldEventHandlerMixin} read the name of a sound, which only the client has a method for. */
@Mixin(SoundEvent.class)
public interface SoundEventAccessor {

    @Accessor("soundName")
    ResourceLocation pepesmending$getName();

}
