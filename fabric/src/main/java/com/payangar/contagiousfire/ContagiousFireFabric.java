package com.payangar.contagiousfire;

import net.fabricmc.api.ModInitializer;

public class ContagiousFireFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        // All behavior is implemented through the common EntityMixin; nothing to register.
        Constants.LOG.info("{} loaded.", Constants.MOD_NAME);
    }
}
