package com.sumirelabs.pepesmending.mixin.expandedevents;

import java.util.Collections;
import java.util.List;
import java.util.Random;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.expandedevents.api.event.GenerateEnchantmentListEvent;
import com.expandedevents.utils.IEnchantmentTableEvent;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerEnchantment;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

/**
 * Fills in the lapis cost and enchantments that Expanded Events fails to set on Cleanroom.
 * <p>
 * Expanded Events finds the enchantment slot by counting int variables in {@code onCraftMatrixChanged}. Cleanroom
 * removed an unused one, so its hook is silently skipped: the cost stays at the placeholder 32767 and enchanting does
 * nothing. This runs the same event afterwards, but only for slots the hook did not handle.
 */
@Mixin(ContainerEnchantment.class)
public abstract class ContainerEnchantmentMixin {

    /** The value Expanded Events starts with. */
    @Unique private static final int PEPESMENDING$UNSET_COST = 32767;

    @Shadow public IInventory tableInventory;
    @Shadow @Final private World world;
    @Shadow @Final private BlockPos position;
    @Shadow @Final private Random rand;
    @Shadow public int xpSeed;
    @Shadow public int[] enchantLevels;
    @Shadow public int[] enchantClue;
    @Shadow public int[] worldClue;

    @Unique private EntityPlayer pepesmending$player;
    /** Results per slot, or null where Expanded Events did its own work. */
    @Unique private List<EnchantmentData>[] pepesmending$enchantments;

    @Shadow
    private List<EnchantmentData> getEnchantmentList(ItemStack stack, int enchantSlot, int level) {
        throw new AssertionError();
    }

    @Inject(
        method = "<init>(Lnet/minecraft/entity/player/InventoryPlayer;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)V",
        at = @At("TAIL"))
    private void pepesmending$rememberPlayer(InventoryPlayer inventory, World world, BlockPos pos, CallbackInfo ci) {
        pepesmending$player = inventory.player;
    }

    /**
     * Runs right before the table rolls new enchantments, on the server only. Any earlier would be wrong: enchanting a
     * book also gets here before the lapis is taken, and the cost must still be set then.
     */
    @SuppressWarnings("unchecked")
    @Inject(
        method = "onCraftMatrixChanged",
        at = @At(value = "INVOKE", target = "Ljava/util/Random;setSeed(J)V", remap = false))
    private void pepesmending$clearCosts(IInventory inventory, CallbackInfo ci) {
        pepesmending$enchantments = new List[3];
        for (int slot = 0; slot < 3; slot++) {
            ((IEnchantmentTableEvent) this).ee$setReagentCost(slot, PEPESMENDING$UNSET_COST);
        }
    }

    @Inject(
        method = "onCraftMatrixChanged",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/inventory/ContainerEnchantment;detectAndSendChanges()V"))
    private void pepesmending$fillMissingCosts(IInventory inventory, CallbackInfo ci) {
        IEnchantmentTableEvent table = (IEnchantmentTableEvent) this;
        for (int slot = 0; slot < 3; slot++) {
            if (enchantLevels[slot] > 0 && table.ee$getReagentCost(slot) == PEPESMENDING$UNSET_COST) {
                pepesmending$generate(table, slot);
            }
        }
    }

    /** Same steps as the skipped hook. */
    @Unique
    private void pepesmending$generate(IEnchantmentTableEvent table, int slot) {
        ItemStack stack = tableInventory.getStackInSlot(0);
        ItemStack reagent = tableInventory.getStackInSlot(1);
        enchantClue[slot] = -1;
        worldClue[slot] = -1;
        pepesmending$enchantments[slot] = Collections.emptyList();
        // The remaining container of a stacked reagent would have nowhere to go.
        if (reagent.getItem().hasContainerItem(reagent) && reagent.getCount() != 1) return;

        // Seeds the random again, so the clue is the one the table picked before.
        List<EnchantmentData> list = getEnchantmentList(stack, slot, enchantLevels[slot]);
        GenerateEnchantmentListEvent event = new GenerateEnchantmentListEvent(
            world, position, pepesmending$player, stack, reagent, xpSeed, slot, enchantLevels[slot], list);
        MinecraftForge.EVENT_BUS.post(event);
        List<EnchantmentData> result = event.getEnchantments();
        if (result.isEmpty()) return;

        EnchantmentData clue = result.get(rand.nextInt(result.size()));
        enchantLevels[slot] = event.getRequiredLevel();
        enchantClue[slot] = Enchantment.getEnchantmentID(clue.enchantment);
        worldClue[slot] = clue.enchantmentLevel;
        table.ee$setEnchantmentLevelCost(slot, event.getLevelCost());
        table.ee$setReagentCost(slot, event.getReagentCost());
        pepesmending$enchantments[slot] = result;
    }

    @ModifyVariable(method = "enchantItem", at = @At("STORE"), ordinal = 0)
    private List<EnchantmentData> pepesmending$applyMissingEnchantments(List<EnchantmentData> list, EntityPlayer player,
        int slot) {
        List<EnchantmentData> missing = pepesmending$enchantments == null ? null : pepesmending$enchantments[slot];
        return missing != null ? missing : list;
    }

}
