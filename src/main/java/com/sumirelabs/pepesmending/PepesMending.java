package com.sumirelabs.pepesmending;

import com.sumirelabs.pepesmending.forge.ModFiles;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLLoadCompleteEvent;

/** Makes the patches show up as a mod. Nearly all work happens in the Mixins, which need MixinBooter to apply. */
@Mod(
    modid = Reference.MOD_ID,
    name = Reference.MOD_NAME,
    version = Reference.VERSION,
    dependencies = "required-after:mixinbooter@[11.18,)",
    updateJSON = "@{MOD_UPDATE_JSON}")
public class PepesMending {

    @Mod.EventHandler
    public void onLoadComplete(FMLLoadCompleteEvent event) {
        ModFiles.closeAll();
    }

}
