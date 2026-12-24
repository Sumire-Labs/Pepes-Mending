package com.sumirelabs.pepesmending.mixin.valkyrienskies;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Fixes players being disconnected when they use the ship controls or a wire on a dedicated server.
 * <p>
 * The name of a network channel can have up to 20 characters. This one has 23, so Minecraft can't read the messages.
 */
@Pseudo
@Mixin(targets = "org.valkyrienskies.addon.control.ValkyrienSkiesControl", remap = false)
public abstract class ValkyrienSkiesControlMixin {

    @ModifyConstant(method = "registerNetworks", constant = @Constant(stringValue = "vs-control-control-node"))
    private String pepesmending$shortenName(String name) {
        return "vs-control-node";
    }

}
