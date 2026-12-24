package com.sumirelabs.pepesmending;

import net.minecraftforge.fml.common.Mod;

/** Only makes the patches show up as a mod. The work happens in the Mixins, which need MixinBooter to apply. */
@Mod(
    modid = Reference.MOD_ID,
    name = Reference.MOD_NAME,
    version = Reference.VERSION,
    dependencies = "required-after:mixinbooter@[11.18,)",
    updateJSON = "@{MOD_UPDATE_JSON}")
public class PepesMending {}
