package com.sumirelabs.pepesmending.mixin.valkyrienskies;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;

/**
 * Shows the new mode when switching the Wrench on dedicated servers.
 * <p>
 * The server translated the message with a class that only the client has. Now each client translates it.
 */
@Pseudo
@Mixin(targets = "org.valkyrienskies.addon.control.item.ItemVSWrench", remap = false)
public abstract class ItemVSWrenchMixin {

    /** {@code I18n.format} in {@code onItemUse} */
    @Redirect(
        method = "func_180614_a",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/resources/I18n;func_135052_a(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;"))
    private String pepesmending$keepKey(String key, Object[] args) {
        return key;
    }

    /** {@code sendMessage} in {@code onItemUse}. The text is a color followed by the key. */
    @ModifyArg(
        method = "func_180614_a",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/EntityPlayer;func_145747_a(Lnet/minecraft/util/text/ITextComponent;)V"))
    private ITextComponent pepesmending$translateOnClient(ITextComponent message) {
        String key = TextFormatting.getTextWithoutFormattingCodes(message.getUnformattedComponentText());
        ITextComponent translated = new TextComponentTranslation(key);
        translated.getStyle().setColor(TextFormatting.BLUE);
        return translated;
    }

}
