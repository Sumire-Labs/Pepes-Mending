package com.sumirelabs.pepesmending.mixin.rftools;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import mcjty.lib.container.ContainerFactory;
import mcjty.lib.container.GenericContainer;
import mcjty.rftools.items.modifier.ModifierContainer;
import mcjty.rftools.items.storage.StorageFilterContainer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.item.ItemStack;

/**
 * Keeps the Modifier and the Filter Module in the player's hand while their window is open.
 * <p>
 * RFTools doesn't let players pick them up, but they could still be swapped with the number keys. The next change in
 * the window then crashed the game, and a Modifier that was swapped into its own slot was lost.
 */
@Mixin({ ModifierContainer.class, StorageFilterContainer.class })
public abstract class HeldModuleContainerMixin extends GenericContainer {

    @Shadow(remap = false) private int cardIndex;

    protected HeldModuleContainerMixin(ContainerFactory factory) {
        super(factory);
    }

    @Override
    public ItemStack slotClick(int slot, int button, ClickType type, EntityPlayer player) {
        if (type == ClickType.SWAP && button == cardIndex) return ItemStack.EMPTY;
        return super.slotClick(slot, button, type, player);
    }

}
