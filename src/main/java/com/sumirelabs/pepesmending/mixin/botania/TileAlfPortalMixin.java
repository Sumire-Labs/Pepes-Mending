package com.sumirelabs.pepesmending.mixin.botania;

import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import vazkii.botania.common.block.tile.TileAlfPortal;

/**
 * Draws the green film of the Elven Gateway after everything that isn't translucent.
 * <p>
 * It was drawn among the other block entities and hid those that came after it, as well as water and stained glass.
 */
@Mixin(TileAlfPortal.class)
public abstract class TileAlfPortalMixin extends TileEntity {

    @Override
    public boolean shouldRenderInPass(int pass) {
        return pass == 1;
    }

}
