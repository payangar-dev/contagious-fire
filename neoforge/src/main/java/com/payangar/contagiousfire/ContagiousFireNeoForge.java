package com.payangar.contagiousfire;

import net.neoforged.fml.common.Mod;

@Mod(Constants.MOD_ID)
public class ContagiousFireNeoForge {

    public ContagiousFireNeoForge() {
        // All behavior is implemented through the common EntityMixin; nothing to register.
        Constants.LOG.info("{} loaded.", Constants.MOD_NAME);
    }
}
