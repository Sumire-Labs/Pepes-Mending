package com.sumirelabs.pepesmending.mixin.cleanroom;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.sumirelabs.pepesmending.cleanroom.EventDispatcher;
import com.sumirelabs.pepesmending.cleanroom.EventDispatchers;

import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventBus;
import net.minecraftforge.fml.common.eventhandler.IEventExceptionHandler;
import net.minecraftforge.fml.common.eventhandler.IEventListener;

/** Sends events that happen often through {@link EventDispatcher}. */
@Mixin(value = EventBus.class, remap = false)
public abstract class EventBusMixin {

    @Unique
    private static final IEventListener[] pepesmending$NONE = new IEventListener[0];

    @Shadow
    private IEventExceptionHandler exceptionHandler;

    @Unique
    private final EventDispatchers pepesmending$dispatchers = new EventDispatchers();

    @ModifyExpressionValue(
        method = "post",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraftforge/fml/common/eventhandler/ListenerList;getListeners(I)[Lnet/minecraftforge/fml/common/eventhandler/IEventListener;"))
    private IEventListener[] pepesmending$dispatch(IEventListener[] listeners, @Local(argsOnly = true) Event event) {
        EventDispatcher dispatcher = pepesmending$dispatchers.get(event.getListenerList(), listeners);
        if (dispatcher == null) return listeners;
        dispatcher.post(event, (EventBus) (Object) this, exceptionHandler);
        return pepesmending$NONE; // All of them are done.
    }

}
