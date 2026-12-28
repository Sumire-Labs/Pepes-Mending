package com.sumirelabs.pepesmending.mixin.ae2stuff;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.sumirelabs.pepesmending.ae2stuff.InscriberModels;

import net.minecraftforge.client.model.ModelLoaderRegistry;

/** Provides the models that {@link BlockInscriberMixin} needs. */
@Pseudo
@Mixin(targets = "net.bdew.ae2stuff.ClientProxy", remap = false)
public abstract class ClientProxyMixin {

    @Inject(method = "preInit", at = @At("TAIL"))
    private void pepesmending$addInscriberModels(CallbackInfo ci) {
        ModelLoaderRegistry.registerLoader(new InscriberModels());
    }

}
