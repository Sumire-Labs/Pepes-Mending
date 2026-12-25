package com.sumirelabs.pepesmending.mixin.valkyrienskies;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import com.sumirelabs.pepesmending.valkyrienskies.ClientMethods;

/**
 * Makes dedicated servers start with Valkyrien Skies 2.3.1.
 * <p>
 * A class that both sides use got a method for rowing ships that only the client can load. {@link ClientMethods}
 * removes it before this is applied.
 */
@Pseudo
@Mixin(targets = "org.valkyrienskies.mod.common.util.ValkyrienUtils", remap = false)
public abstract class ValkyrienUtilsServerMixin {}
